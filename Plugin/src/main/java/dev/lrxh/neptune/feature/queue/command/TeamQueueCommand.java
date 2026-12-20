package dev.lrxh.neptune.feature.queue.command;

import com.jonahseguin.drink.annotation.Command;
import com.jonahseguin.drink.annotation.Sender;
import dev.lrxh.neptune.configs.impl.MessagesLocale;
import dev.lrxh.neptune.feature.queue.QueueEntry;
import dev.lrxh.neptune.feature.queue.QueueService;
import dev.lrxh.neptune.feature.queue.TeamQueueSettings;
import dev.lrxh.neptune.game.kit.Kit;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;

import javax.inject.Named;

public class TeamQueueCommand {
    @Command(name = "", desc = "", usage = "<kit> <size>")
    public void queue(@Sender Player player, @Named("kit") Kit kit, @Named("size") int size) {
        if (!TeamQueueSettings.isAvailable(kit, size)) {
            MessagesLocale.TEAM_QUEUE_INVALID.send(player, TagResolver.resolver(
                    Placeholder.unparsed("size", String.valueOf(size))));
            return;
        }
        QueueService.get().add(new QueueEntry(kit, player.getUniqueId(), size), true);
    }
}
