package dev.lrxh.neptune.game.match;

import dev.lrxh.api.events.MatchBridgeScoreEvent;
import dev.lrxh.neptune.configs.impl.MessagesLocale;
import dev.lrxh.neptune.configs.impl.SettingsLocale;
import dev.lrxh.neptune.game.match.impl.MatchState;
import dev.lrxh.neptune.game.match.impl.participant.Participant;
import dev.lrxh.neptune.game.match.impl.participant.ParticipantColor;
import dev.lrxh.neptune.game.match.impl.solo.SoloFightMatch;
import dev.lrxh.neptune.game.match.impl.team.MatchTeam;
import dev.lrxh.neptune.game.match.impl.team.TeamFightMatch;
import dev.lrxh.neptune.game.match.tasks.MatchSecondRoundRunnable;
import dev.lrxh.neptune.utils.CC;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.util.BoundingBox;

import java.util.List;

public final class BridgesService {
    private BridgesService() {
    }

    public static void checkGoal(Match match, Participant participant) {
        Player player = participant.getPlayer();
        if (player == null || match.getState() != MatchState.IN_ROUND || participant.isDead()) return;
        Block portal = findPortal(player);
        if (portal == null) return;
        if (getOwner(match, portal.getLocation()) == participant.getColor()) {
            player.setFallDistance(0);
            match.teleportPlayerToPosition(participant);
            return;
        }
        score(match, participant);
    }

    public static boolean isProtected(Match match, Location location) {
        Block block = location.getBlock();
        for (int y = block.getY(); y >= match.getArena().getMin().getBlockY(); y--) {
            Material type = block.getWorld().getType(block.getX(), y, block.getZ());
            if (type == Material.END_PORTAL) return true;
            if (y != block.getY() && type.isSolid()) break;
        }
        int radius = SettingsLocale.BRIDGES_SPAWN_PROTECTION.getInt();
        return location.distanceSquared(match.getArena().getRedSpawn()) <= radius * radius
                || location.distanceSquared(match.getArena().getBlueSpawn()) <= radius * radius;
    }

    public static List<String> scoreboard(Match match, Participant participant, List<String> lines) {
        Participant viewParticipant = participant == null ? match.getParticipantsList().getFirst() : participant;
        int own;
        int enemy;
        if (match instanceof TeamFightMatch teamMatch) {
            MatchTeam team = teamMatch.getParticipantTeam(viewParticipant);
            own = team.getPoints();
            enemy = team.getOpponentTeam().getPoints();
        } else {
            Participant opponent = match.getParticipantsList().stream()
                    .filter(candidate -> candidate != viewParticipant)
                    .findFirst()
                    .orElse(viewParticipant);
            own = viewParticipant.getPoints();
            enemy = opponent.getPoints();
        }
        return lines.stream()
                .map(line -> line.replace("<bridges-own>", String.valueOf(own))
                        .replace("<bridges-enemy>", String.valueOf(enemy))
                        .replace("<bridges-limit>", String.valueOf(match.getRounds())))
                .toList();
    }

    private static void score(Match match, Participant scorer) {
        if (match.getState() != MatchState.IN_ROUND) return;
        match.setState(MatchState.STARTING);
        int redPoints;
        int bluePoints;
        if (match instanceof TeamFightMatch teamMatch) {
            MatchTeam team = teamMatch.getParticipantTeam(scorer);
            team.addPoint();
            redPoints = teamMatch.getRedTeam().getPoints();
            bluePoints = teamMatch.getBlueTeam().getPoints();
            announceScore(match, scorer, redPoints, bluePoints);
            if (team.getPoints() >= match.getRounds()) {
                teamMatch.setEnded(true);
                teamMatch.setWinnerTeam(team);
                teamMatch.end(team.getOpponentTeam().participants().getFirst());
                Bukkit.getPluginManager().callEvent(new MatchBridgeScoreEvent(match, scorer, redPoints, bluePoints));
                return;
            }
        } else if (match instanceof SoloFightMatch soloMatch) {
            scorer.addWin();
            Participant opponent = soloMatch.getParticipantA() == scorer ? soloMatch.getParticipantB() : soloMatch.getParticipantA();
            redPoints = scorer.getColor() == ParticipantColor.RED ? scorer.getPoints() : opponent.getPoints();
            bluePoints = scorer.getColor() == ParticipantColor.BLUE ? scorer.getPoints() : opponent.getPoints();
            announceScore(match, scorer, redPoints, bluePoints);
            if (scorer.getPoints() >= match.getRounds()) {
                soloMatch.setEnded(true);
                soloMatch.end(opponent);
                Bukkit.getPluginManager().callEvent(new MatchBridgeScoreEvent(match, scorer, redPoints, bluePoints));
                return;
            }
        } else {
            return;
        }
        Bukkit.getPluginManager().callEvent(new MatchBridgeScoreEvent(match, scorer, redPoints, bluePoints));
        match.resetArena();
        match.getPlacedBlocks().clear();
        match.getChanges().clear();
        match.getLiquids().clear();
        new MatchSecondRoundRunnable(match, null).start(0L, 20L);
    }

    private static void announceScore(Match match, Participant scorer, int redPoints, int bluePoints) {
        TagResolver resolver = TagResolver.resolver(
                Placeholder.unparsed("player", scorer.getNameUnColored()),
                Placeholder.unparsed("red", String.valueOf(redPoints)),
                Placeholder.unparsed("blue", String.valueOf(bluePoints)),
                Placeholder.unparsed("limit", String.valueOf(match.getRounds())));
        match.broadcast(MessagesLocale.BRIDGES_SCORE, resolver);
        match.sendTitle(CC.color(MessagesLocale.BRIDGES_SCORE_TITLE_HEADER.getString().replace("<player>", scorer.getNameUnColored())),
                CC.color(MessagesLocale.BRIDGES_SCORE_TITLE_FOOTER.getString()
                        .replace("<red>", String.valueOf(redPoints))
                        .replace("<blue>", String.valueOf(bluePoints))
                        .replace("<limit>", String.valueOf(match.getRounds()))), 20);
    }

    private static Block findPortal(Player player) {
        BoundingBox box = player.getBoundingBox();
        for (double x : new double[]{box.getMinX(), box.getMaxX()}) {
            for (double z : new double[]{box.getMinZ(), box.getMaxZ()}) {
                for (double y = box.getMinY(); y < box.getMaxY(); y++) {
                    Block block = new Location(player.getWorld(), x, y, z).getBlock();
                    if (block.getType() == Material.END_PORTAL) return block;
                }
            }
        }
        return null;
    }

    // a goal belongs to the team that spawns closer to it, so arenas need no extra setup
    private static ParticipantColor getOwner(Match match, Location goal) {
        return goal.distanceSquared(match.getArena().getRedSpawn()) <= goal.distanceSquared(match.getArena().getBlueSpawn())
                ? ParticipantColor.RED : ParticipantColor.BLUE;
    }
}
