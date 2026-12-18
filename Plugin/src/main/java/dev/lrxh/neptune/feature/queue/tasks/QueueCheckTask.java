package dev.lrxh.neptune.feature.queue.tasks;

import dev.lrxh.neptune.API;
import dev.lrxh.neptune.configs.impl.MessagesLocale;
import dev.lrxh.neptune.feature.queue.QueueEntry;
import dev.lrxh.neptune.feature.queue.QueueService;
import dev.lrxh.neptune.game.kit.Kit;
import dev.lrxh.neptune.game.match.MatchService;
import dev.lrxh.neptune.game.match.impl.participant.Participant;
import dev.lrxh.neptune.profile.impl.Profile;
import dev.lrxh.neptune.utils.CC;
import dev.lrxh.neptune.utils.PlayerUtil;
import dev.lrxh.neptune.utils.tasks.NeptuneRunnable;
import dev.lrxh.neptune.utils.tasks.TaskScheduler;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.UUID;

public class QueueCheckTask extends NeptuneRunnable {
    private static final long PING_BYPASS_MILLIS = 10_000L;

    @Override
    public void run() {

        for (Queue<QueueEntry> queue : QueueService.get().getAllQueues().values()) {
            for (QueueEntry entry : queue) {
                Profile profile = API.getProfile(entry.getUuid());
                if (profile != null && profile.getPlayer() != null) {
                    Player player = profile.getPlayer();
                    player.sendActionBar(CC.returnMessage(player, MessagesLocale.QUEUE_ACTION_BAR.getString()));
                }
            }
        }

        for (Map.Entry<Kit, Queue<QueueEntry>> entry : QueueService.get().getAllQueues().entrySet()) {
            Kit kit = entry.getKey();
            Queue<QueueEntry> kitQueue = entry.getValue();


            if (kitQueue.size() < 2) {
                continue;
            }

            QueueEntry[] pair = findCompatiblePair(new ArrayList<>(kitQueue));
            if (pair == null) {
                continue;
            }
            QueueEntry queueEntry1 = pair[0];
            QueueEntry queueEntry2 = pair[1];
            QueueService.get().remove(queueEntry1);
            QueueService.get().remove(queueEntry2);

            UUID uuid1 = queueEntry1.getUuid();
            UUID uuid2 = queueEntry2.getUuid();

            Profile profile1 = API.getProfile(uuid1);
            Profile profile2 = API.getProfile(uuid2);

            int ping1 = PlayerUtil.getPing(uuid1);
            int ping2 = PlayerUtil.getPing(uuid2);

            Player player1 = profile1.getPlayer();
            Player player2 = profile2.getPlayer();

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

    private QueueEntry[] findCompatiblePair(List<QueueEntry> entries) {
        for (int i = 0; i < entries.size(); i++) {
            QueueEntry first = entries.get(i);
            Profile firstProfile = API.getProfile(first.getUuid());
            if (firstProfile == null || firstProfile.getPlayer() == null) {
                continue;
            }
            for (int j = i + 1; j < entries.size(); j++) {
                QueueEntry second = entries.get(j);
                Profile secondProfile = API.getProfile(second.getUuid());
                if (secondProfile == null || secondProfile.getPlayer() == null) {
                    continue;
                }
                int firstPing = PlayerUtil.getPing(first.getUuid());
                int secondPing = PlayerUtil.getPing(second.getUuid());
                boolean pingInRange = secondPing <= firstProfile.getSettingData().getMaxPing()
                        && firstPing <= secondProfile.getSettingData().getMaxPing();
                boolean waitedTooLong = first.getTime().getElapsed() >= PING_BYPASS_MILLIS
                        || second.getTime().getElapsed() >= PING_BYPASS_MILLIS;
                if (pingInRange || waitedTooLong) {
                    return new QueueEntry[]{first, second};
                }
            }
        }
        return null;
    }

}
