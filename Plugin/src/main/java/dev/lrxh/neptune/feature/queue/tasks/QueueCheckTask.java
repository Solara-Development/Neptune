package dev.lrxh.neptune.feature.queue.tasks;

import dev.lrxh.api.arena.IArena;
import dev.lrxh.neptune.API;
import dev.lrxh.neptune.configs.impl.MessagesLocale;
import dev.lrxh.neptune.feature.queue.QueueEntry;
import dev.lrxh.neptune.feature.queue.QueueService;
import dev.lrxh.neptune.feature.queue.TeamQueueSettings;
import dev.lrxh.neptune.game.kit.Kit;
import dev.lrxh.neptune.game.match.MatchService;
import dev.lrxh.neptune.game.match.impl.participant.Participant;
import dev.lrxh.neptune.game.match.impl.team.MatchTeam;
import dev.lrxh.neptune.profile.data.SettingData;
import dev.lrxh.neptune.profile.impl.Profile;
import dev.lrxh.neptune.utils.CC;
import dev.lrxh.neptune.utils.PlayerUtil;
import dev.lrxh.neptune.utils.tasks.NeptuneRunnable;
import dev.lrxh.neptune.utils.tasks.TaskScheduler;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.UUID;

public class QueueCheckTask extends NeptuneRunnable {
    @Override
    public void run() {

        for (Queue<QueueEntry> queue : QueueService.get().getAllQueues().values()) {
            for (QueueEntry entry : queue) {
                Profile profile = API.getProfile(entry.getUuid());
                if (profile != null && profile.getPlayer() != null) {
                    Player player = profile.getPlayer();
                    player.sendActionBar(CC.returnMessage(player, MessagesLocale.QUEUE_ACTION_BAR.getString()
                            .replace("<mode>", entry.getTeamSize() + "v" + entry.getTeamSize())));
                }
            }
        }

        for (Map.Entry<Kit, Queue<QueueEntry>> entry : QueueService.get().getAllQueues().entrySet()) {
            Kit kit = entry.getKey();
            checkTeamQueues(kit);
            List<QueueEntry> kitQueue = QueueService.get().getEntries(kit, 1);


            if (kitQueue.size() < 2) {
                continue;
            }

            QueueEntry queueEntry1 = QueueService.get().poll(kit);
            QueueEntry queueEntry2 = QueueService.get().poll(kit);

            UUID uuid1 = queueEntry1.getUuid();
            UUID uuid2 = queueEntry2.getUuid();

            Profile profile1 = API.getProfile(uuid1);
            Profile profile2 = API.getProfile(uuid2);

            if (!queueEntry1.getKit().equals(queueEntry2.getKit())) {
                QueueService.get().add(queueEntry1, false);
                QueueService.get().add(queueEntry2, false);
                continue;
            }

            SettingData settings1 = profile1.getSettingData();
            SettingData settings2 = profile2.getSettingData();

            int ping1 = PlayerUtil.getPing(uuid1);
            int ping2 = PlayerUtil.getPing(uuid2);

            boolean pingInRange = ping2 <= settings1.getMaxPing() && ping1 <= settings2.getMaxPing();
            // bypass ping range once a player has waited 10s
            boolean waitedTooLong = queueEntry1.getTime().getElapsed() >= 10_000
                    || queueEntry2.getTime().getElapsed() >= 10_000;

            if (!pingInRange && !waitedTooLong) {
                QueueService.get().add(queueEntry1, false);
                QueueService.get().add(queueEntry2, false);
                continue;
            }

            Player player1 = profile1.getPlayer();
            Player player2 = profile2.getPlayer();
            if (player1 == null || player2 == null) {
                continue;
            }

            kit.getRandomArena().thenAccept(arena -> {
                if (arena == null) {
                    QueueService.get().add(queueEntry1, false);
                    QueueService.get().add(queueEntry2, false);
                    return;
                }

                Participant participant1 = new Participant(player1);
                Participant participant2 = new Participant(player2);

                MessagesLocale.MATCH_FOUND.send(uuid1, TagResolver.resolver(
                        Placeholder.parsed("kit", kit.getDisplayName()),
                        Placeholder.parsed("arena", arena.getDisplayName()),
                        Placeholder.unparsed("opponent", participant2.getNameUnColored()),
                        Placeholder.unparsed("opponent-ping", String.valueOf(ping2)),
                        Placeholder.unparsed("opponent-elo", String.valueOf(profile2.getGameData().get(kit).getElo())),
                        Placeholder.unparsed("elo", String.valueOf(profile1.getGameData().get(kit).getElo())),
                        Placeholder.unparsed("ping", String.valueOf(ping1))));

                MessagesLocale.MATCH_FOUND.send(uuid2, TagResolver.resolver(
                        Placeholder.parsed("kit", kit.getDisplayName()),
                        Placeholder.parsed("arena", arena.getDisplayName()),
                        Placeholder.unparsed("opponent", participant1.getNameUnColored()),
                        Placeholder.unparsed("opponent-ping", String.valueOf(ping1)),
                        Placeholder.unparsed("opponent-elo", String.valueOf(profile1.getGameData().get(kit).getElo())),
                        Placeholder.unparsed("elo", String.valueOf(profile2.getGameData().get(kit).getElo())),
                        Placeholder.unparsed("ping", String.valueOf(ping2))));

                TaskScheduler.get().startTaskCurrentTick(new NeptuneRunnable() {
                    @Override
                    public void run() {
                        MatchService.get().startMatch(participant1, participant2, kit, arena, false,
                                kit.getRounds());
                    }
                });
            });
        }
    }

    private void checkTeamQueues(Kit kit) {
        for (int size : TeamQueueSettings.getSizes(kit)) {
            List<QueueEntry> waiting = QueueService.get().getEntries(kit, size).stream().filter(this::isWaiting).toList();
            if (waiting.size() < size * 2) {
                continue;
            }
            List<QueueEntry> selected = new ArrayList<>(waiting.subList(0, size * 2));

            // players stay in the queue until an arena is found, so nobody loses their place
            kit.getRandomArena().thenAccept(arena -> {
                if (arena == null) {
                    return;
                }
                TaskScheduler.get().startTaskCurrentTick(new NeptuneRunnable() {
                    @Override
                    public void run() {
                        if (!selected.stream().allMatch(QueueCheckTask.this::isWaiting)) {
                            arena.remove();
                            return;
                        }
                        startTeamMatch(kit, arena, selected);
                    }
                });
            });
        }
    }

    private boolean isWaiting(QueueEntry entry) {
        Profile profile = API.getProfile(entry.getUuid());
        return profile != null && profile.getPlayer() != null && QueueService.get().get(entry.getUuid()) == entry;
    }

    private void startTeamMatch(Kit kit, IArena arena, List<QueueEntry> selected) {
        List<Participant> participants = new ArrayList<>();
        for (QueueEntry entry : selected) {
            QueueService.get().remove(entry);
            participants.add(new Participant(API.getProfile(entry.getUuid()).getPlayer()));
        }
        Collections.shuffle(participants);

        int size = participants.size() / 2;
        MatchTeam teamA = new MatchTeam(new ArrayList<>(participants.subList(0, size)));
        MatchTeam teamB = new MatchTeam(new ArrayList<>(participants.subList(size, size * 2)));
        teamA.setOpponentTeam(teamB);
        teamB.setOpponentTeam(teamA);

        for (Participant participant : participants) {
            MatchTeam own = teamA.participants().contains(participant) ? teamA : teamB;
            MessagesLocale.TEAM_MATCH_FOUND.send(participant.getPlayerUUID(), TagResolver.resolver(
                    Placeholder.parsed("kit", kit.getDisplayName()),
                    Placeholder.parsed("arena", arena.getDisplayName()),
                    Placeholder.unparsed("mode", size + "v" + size),
                    Placeholder.unparsed("teammates", own.getTeamNames()),
                    Placeholder.unparsed("opponents", own.getOpponentTeam().getTeamNames())));
        }
        MatchService.get().startMatch(teamA, teamB, kit, arena);
    }
}
