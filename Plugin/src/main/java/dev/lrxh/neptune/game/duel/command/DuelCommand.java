package dev.lrxh.neptune.game.duel.command;

import com.jonahseguin.drink.annotation.Command;
import com.jonahseguin.drink.annotation.Sender;
import dev.lrxh.neptune.API;
import dev.lrxh.neptune.configs.impl.MessagesLocale;
import dev.lrxh.neptune.feature.party.Party;
import dev.lrxh.neptune.game.duel.DuelRequest;
import dev.lrxh.neptune.game.duel.menu.KitSelectMenu;
import dev.lrxh.neptune.game.kit.Kit;
import dev.lrxh.neptune.profile.data.GameData;
import dev.lrxh.neptune.profile.data.ProfileState;
import dev.lrxh.neptune.profile.impl.Profile;
import dev.lrxh.neptune.providers.request.Request;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

public class DuelCommand {

    private boolean canSendDuel(Player player, Player target) {
        Profile userProfile = API.getProfile(player);
        Profile targetProfile = API.getProfile(target);

        if (userProfile.getMatch() != null) {
            MessagesLocale.YOU_CANT_SEND_DUEL.send(player.getUniqueId());
            return false;
        }

        if (player.getName().equalsIgnoreCase(target.getName())) {
            MessagesLocale.CANT_DUEL_SELF.send(player.getUniqueId());
            return false;
        }

        if (targetProfile.getMatch() != null || targetProfile.hasState(ProfileState.IN_KIT_EDITOR)
                || !targetProfile.getSettingData().isAllowDuels()) {
            MessagesLocale.PLAYER_CANT_ACCEPT_DUEL.send(player.getUniqueId());
            return false;
        }

        if (targetProfile.getGameData().getRequests().contains(player.getUniqueId())) {
            MessagesLocale.DUEL_ALREADY_SENT.send(player.getUniqueId(),
                    Placeholder.unparsed("player", target.getName()));
            return false;
        }

        if (userProfile.getState().equals(ProfileState.IN_PARTY)
                && !targetProfile.getState().equals(ProfileState.IN_PARTY)
                || targetProfile.getState().equals(ProfileState.IN_PARTY)
                && !userProfile.getState().equals(ProfileState.IN_PARTY)) {
            MessagesLocale.YOU_CANT_SEND_DUEL.send(player.getUniqueId());
            return false;
        }

        if (targetProfile.getState().equals(ProfileState.IN_PARTY)
                && !targetProfile.getGameData().getParty().isLeader(target.getUniqueId())) {
            MessagesLocale.PLAYER_CANT_ACCEPT_DUEL.send(player.getUniqueId());
            return false;
        }

        if (userProfile.getState().equals(ProfileState.IN_PARTY)
                && targetProfile.getState().equals(ProfileState.IN_PARTY)) {
            Party userParty = userProfile.getGameData().getParty();
            Party targetParty = targetProfile.getGameData().getParty();
            if (!userParty.isDuelRequest() || !targetParty.isDuelRequest()) {
                MessagesLocale.YOU_CANT_SEND_DUEL.send(player.getUniqueId());
                return false;
            }
        }

        return true;
    }

    @Command(name = "", desc = "", usage = "<player>")
    public void duel(@Sender Player player, Player target) {
        if (!canSendDuel(player, target)) return;
        Profile userProfile = API.getProfile(player);
        new KitSelectMenu(target, userProfile.getState().equals(ProfileState.IN_PARTY)).open(player);
    }

    @Command(name = "accept-uuid", desc = "", usage = "<uuid>", hidden = true)
    public void acceptUUID(@Sender Player player, UUID uuid) {
        Profile profile = API.getProfile(player);
        GameData playerGameData = profile.getGameData();

        if (profile.getMatch() != null
                || profile.hasState(ProfileState.IN_SPECTATOR, ProfileState.IN_KIT_EDITOR)) {
            MessagesLocale.YOU_CANT_SEND_DUEL.send(player.getUniqueId());
            return;
        }

        Player target = Bukkit.getPlayer(uuid);
        if (target == null) {
            MessagesLocale.DUEL_NOT_ONLINE.send(player.getUniqueId());
            return;
        }

        Profile targetProfile = API.getProfile(target);
        Request request = playerGameData.getRequests().get(uuid);
        if (!(request instanceof DuelRequest duelRequest)) {
            MessagesLocale.YOU_DONT_HAVE_DUEL_REQUEST.send(player.getUniqueId());
            return;
        }

        if (!duelRequest.isParty() && targetProfile.getState().equals(ProfileState.IN_PARTY)
                || (duelRequest.isParty() && !profile.getState().equals(ProfileState.IN_PARTY))
                || (duelRequest.isParty() && !targetProfile.getState().equals(ProfileState.IN_PARTY))) {
            MessagesLocale.DUEL_REQUEST_COULDNT_BE_ACCEPTED.send(player.getUniqueId());
            return;
        }

        if (targetProfile.getMatch() != null
                || targetProfile.hasState(ProfileState.IN_SPECTATOR, ProfileState.IN_KIT_EDITOR, ProfileState.IN_GAME)) {
            MessagesLocale.DUEL_REQUEST_COULDNT_BE_ACCEPTED.send(player.getUniqueId());
            return;
        }

        profile.acceptDuel(uuid);
    }

    @Command(name = "specific", desc = "", usage = "<player> <kit> <rounds>")
    public void duel(@Sender Player player, Player target, Kit kit, int rounds) {
        if (!canSendDuel(player, target)) return;
        Profile userProfile = API.getProfile(player);
        Profile targetProfile = API.getProfile(target);

        boolean party = userProfile.getState().equals(ProfileState.IN_PARTY)
                && targetProfile.getState().equals(ProfileState.IN_PARTY);

        kit.getRandomArena().thenAccept(arena -> {
            if (arena == null) {
                MessagesLocale.QUEUE_NO_ARENAS.send(player.getUniqueId());
                return;
            }
            DuelRequest duelRequest = new DuelRequest(player.getUniqueId(), kit, arena, party, rounds);
            targetProfile.sendRequest(duelRequest, false);
        });
    }

    @Command(name = "deny-uuid", desc = "", usage = "<uuid>", hidden = true)
    public void denyUUID(@Sender Player player, UUID uuid) {
        Profile profile = API.getProfile(player);
        GameData playerGameData = profile.getGameData();

        Request denyRequest = playerGameData.getRequests().get(uuid);
        if (!(denyRequest instanceof DuelRequest duelRequest)) {
            MessagesLocale.YOU_DONT_HAVE_DUEL_REQUEST.send(player.getUniqueId());
            return;
        }

        Player sender = Bukkit.getPlayer(uuid);
        if (sender == null) {
            duelRequest.getArena().remove();
            playerGameData.removeRequest(uuid);
            return;
        }

        MessagesLocale.DUEL_DENY_SENDER.send(player.getUniqueId(), Placeholder.unparsed("player", sender.getName()));
        MessagesLocale.DUEL_DENY_RECEIVER.send(uuid, Placeholder.unparsed("player", player.getName()));

        duelRequest.getArena().remove();
        playerGameData.removeRequest(uuid);
    }
}
