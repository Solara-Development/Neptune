package dev.lrxh.neptune.feature.queue;

import dev.lrxh.api.queue.IQueueEntry;
import dev.lrxh.neptune.game.kit.Kit;
import dev.lrxh.neptune.utils.Time;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class QueueEntry implements IQueueEntry {
    public final Time time;
    private final Kit kit;
    private final UUID uuid;
    private final int teamSize;

    public QueueEntry(Kit kit, UUID uuid) {
        this(kit, uuid, 1);
    }

    public QueueEntry(Kit kit, UUID uuid, int teamSize) {
        this.kit = kit;
        this.uuid = uuid;
        this.teamSize = teamSize;
        this.time = new Time();
    }


}
