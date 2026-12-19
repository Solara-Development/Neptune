package dev.lrxh.neptune.game.match.impl.team;

import dev.lrxh.api.arena.IArena;
import dev.lrxh.api.events.TeamMatchBedDestroyEvent;
import dev.lrxh.api.match.ITeamFightMatch;
import dev.lrxh.api.match.participant.IParticipant;
import dev.lrxh.api.match.team.IMatchTeam;
import dev.lrxh.neptune.configs.impl.MessagesLocale;
import dev.lrxh.neptune.configs.impl.SettingsLocale;
import dev.lrxh.neptune.configs.impl.SoundsLocale;
import dev.lrxh.neptune.game.kit.Kit;
import dev.lrxh.neptune.game.kit.impl.KitRule;
import dev.lrxh.neptune.game.match.Match;
import dev.lrxh.neptune.game.match.impl.MatchState;
import dev.lrxh.neptune.game.match.impl.participant.DeathCause;
import dev.lrxh.neptune.game.match.impl.participant.Participant;
import dev.lrxh.neptune.game.match.tasks.MatchEndRunnable;
import dev.lrxh.neptune.game.match.tasks.MatchRespawnRunnable;
import dev.lrxh.neptune.utils.CC;
import dev.lrxh.neptune.utils.PlayerUtil;
import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import org.bukkit.Bukkit;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class TeamFightMatch extends Match implements ITeamFightMatch {

    private final MatchTeam redTeam;
    private final MatchTeam blueTeam;
    private MatchTeam winnerTeam;

    public TeamFightMatch(IArena arena, Kit kit, List<Participant> participants,
                          MatchTeam redTeam, MatchTeam blueTeam) {
        super(MatchState.STARTING, arena, kit, participants, kit.is(KitRule.BRIDGES) ? kit.getRounds() : 1, 1, true, false);
        this.redTeam = redTeam;
        this.blueTeam = blueTeam;
    }

    public MatchTeam getParticipantTeam(Participant participant) {
        return redTeam.participants().contains(participant) ? redTeam : blueTeam;
    }

    public IMatchTeam getParticipantTeam(IParticipant participant) {
        return getParticipantTeam((Participant) participant);
    }

    public IMatchTeam getWinner() {
        if (winnerTeam != null) return winnerTeam;
        return redTeam.isLoser() ? blueTeam : redTeam;
    }

    public IMatchTeam getLoser() {
        if (winnerTeam != null) return winnerTeam == redTeam ? blueTeam : redTeam;
        return redTeam.isLoser() ? redTeam : blueTeam;
    }

    @Override
    public void win(Participant winner) {
        setState(MatchState.ENDING);

        new MatchEndRunnable(this).start(0L, 20L);
    }

    @Override
    public void end(Participant loser) {
        setState(MatchState.ENDING);
        MatchTeam winnerTeam = (MatchTeam) getWinner();
        MatchTeam loserTeam = getParticipantTeam(loser);


        winnerTeam.sendTitle(CC.color(MessagesLocale.MATCH_WINNER_TITLE_HEADER.getString()),
                CC.color(MessagesLocale.MATCH_WINNER_TITLE_FOOTER.getString().replace("<player>", MessagesLocale.MATCH_YOU.getString())), 100);

        loserTeam.sendTitle(CC.color(MessagesLocale.MATCH_LOSER_TITLE_HEADER.getString()),
                CC.color(MessagesLocale.MATCH_LOSER_TITLE_FOOTER.getString().replace("<player>", MessagesLocale.MATCH_OPPONENT_TEAM.getString())), 100);

        loser.playKillEffect();

        getKit().removePlaying(winnerTeam.participants().size() + loserTeam.participants().size());

        new MatchEndRunnable(this).start(0L, 20L);
    }


    @Override
    public void sendEndMessage() {
        MatchTeam winnerTeam = (MatchTeam) getWinner();
        MatchTeam loserTeam = winnerTeam == redTeam ? blueTeam : redTeam;

        forEachParticipant(participant ->
                MessagesLocale.MATCH_END_DETAILS_TEAM.send(participant.getPlayerUUID(), TagResolver.resolver(
                        Placeholder.parsed("kit", getKit().getDisplayName()),
                        Placeholder.unparsed("losers", loserTeam.getTeamNames()),
                        Placeholder.unparsed("winners-points", String.valueOf(winnerTeam.getPoints())),
                        Placeholder.unparsed("losers-points", String.valueOf(loserTeam.getPoints())),
                        Placeholder.unparsed("winners", winnerTeam.getTeamNames()),
                        Placeholder.unparsed("losers", loserTeam.getTeamNames())
                )));
    }


    @Override
    public void breakBed(Participant participant, Participant breaker) {
        MatchTeam team = getParticipantTeam(participant);
        team.setBedBroken(true);
        playSound(SoundsLocale.getSound(SoundsLocale.BED_BROKEN));
        TeamMatchBedDestroyEvent event = new TeamMatchBedDestroyEvent(this, team, breaker);
        Bukkit.getPluginManager().callEvent(event);
    }

    @Override
    public void sendTitle(Participant participant, TextComponent header, TextComponent footer, int duration) {
        getParticipantTeam(participant).sendTitle(header, footer, duration);
    }

    @Override
    public void onDeath(Participant participant) {
        if (isEnded()) return;
        if (getKit().is(KitRule.BRIDGES) && !participant.isDisconnected() && !participant.isLeft()) {
            if (participant.isDead()) return;
            incrementDeaths(participant);
            participant.setDead(true);
            sendDeathMessage(participant);
            if (participant.getLastAttacker() != null) {
                participant.getLastAttacker().playSound(SoundsLocale.getSound(SoundsLocale.PLAYER_KILL));
            }
            new MatchRespawnRunnable(this, participant, SettingsLocale.BRIDGES_RESPAWN_SECONDS.getInt()).start(0L, 20L);
            return;
        }
        hideParticipant(participant);
        incrementDeaths(participant);
        participant.setDead(true);

        MatchTeam team = getParticipantTeam(participant);
        team.deadParticipants().add(participant);
        if (!participant.isDisconnected() && !participant.isLeft()) {
            if (getKit().is(KitRule.BED_WARS)) {
                if (!participant.isBedBroken()) {
                    new MatchRespawnRunnable(this, participant).start(0L, 20L);
                    return;
                }
            }

            addSpectator(participant.getPlayer(), participant.getPlayer(), false, false);

            if (participant.getLastAttacker() != null) {
                participant.getLastAttacker().playSound(SoundsLocale.getSound(SoundsLocale.PLAYER_KILL));
            }

            sendDeathMessage(participant);
        }

        boolean allOut = team.participants().stream()
                .allMatch(p -> (p.isDead() && !getKit().is(KitRule.BRIDGES)) || p.isDisconnected() || p.isLeft());

        if (allOut) {
            this.setEnded(true);
            PlayerUtil.doVelocityChange(participant.getPlayerUUID());
            end(participant);
        }
    }

    public boolean onSameTeam(UUID playerUUID, UUID otherUUID) {
        Participant participant = getParticipant(playerUUID);
        Participant other = getParticipant(otherUUID);

        return getParticipantTeam(participant).equals(getParticipantTeam(other));
    }

    @Override
    public void onLeave(Participant participant, boolean quit) {
        if (isEnded()) return;

        participant.setDeathCause(DeathCause.DISCONNECT);
        sendDeathMessage(participant);
        if (quit) {
            participant.setDisconnected(true);
        } else {
            handleLeaveToLobby(participant);
        }

        onDeath(participant);
    }

    @Override
    public void startMatch() {
        setState(MatchState.IN_ROUND);
        showPlayerForSpectators();
        playSound(SoundsLocale.getSound(SoundsLocale.MATCH_START));
        sendTitle(CC.color(MessagesLocale.MATCH_START_TITLE_HEADER.getString()), CC.color(MessagesLocale.MATCH_START_TITLE_FOOTER.getString()), 20);
    }

    public String getWinnerName() {
        return getWinner() != null ? getWinner().getTeamNames() : "";
    }

    public String getLoserName() {
        return getLoser() != null ? getLoser().getTeamNames() : "";
    }
}