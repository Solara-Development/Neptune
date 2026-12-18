package dev.lrxh.neptune.feature.party.command;

import com.jonahseguin.drink.annotation.Command;
import com.jonahseguin.drink.annotation.OptArg;
import com.jonahseguin.drink.annotation.Require;
import com.jonahseguin.drink.annotation.Sender;
import com.jonahseguin.drink.annotation.Text;
import dev.lrxh.neptune.API;
import dev.lrxh.neptune.configs.impl.MessagesLocale;
import dev.lrxh.neptune.feature.party.Party;
import dev.lrxh.neptune.feature.party.impl.PartyRequest;
import dev.lrxh.neptune.feature.party.menu.buttons.events.PartyDuelMenu;
import dev.lrxh.neptune.feature.party.menu.buttons.events.PartyEventsMenu;
import dev.lrxh.neptune.game.duel.menu.KitSelectMenu;
import dev.lrxh.neptune.profile.data.ProfileState;
import dev.lrxh.neptune.profile.impl.Profile;
import dev.lrxh.neptune.providers.request.Request;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import org.bukkit.entity.Player;


public class PartyCommand {

    @Command(name = "help", desc = "")
    public void help(@Sender Player player) {
        MessagesLocale.PARTY_HELP.send(player.getUniqueId());
    }

    @Command(name = "chat", desc = "Send a message to your party chat", usage = "<message>")
    public void chat(@Sender Player player, @OptArg @Text String message) {
        Profile profile = API.getProfile(player);
        Party party = profile.getGameData().getParty();

        if (party == null) {
            MessagesLocale.PARTY_CHAT_NOT_IN_PARTY.send(player.getUniqueId());
            return;
        }

        if (message == null || message.isEmpty()) {
            boolean enabled = !profile.getGameData().isPartyChatEnabled();
            profile.getGameData().setPartyChatEnabled(enabled);
            if (enabled) {
                MessagesLocale.PARTY_CHAT_TOGGLE_ON.send(player.getUniqueId());
            } else {
                MessagesLocale.PARTY_CHAT_TOGGLE_OFF.send(player.getUniqueId());
            }
            return;
        }

        party.chat(player.getUniqueId(), player.getName(), message);
    }

    @Command(name = "create", desc = "")
    public void create(@Sender Player player) {
        Profile profile = API.getProfile(player);
        if (!profile.hasState(ProfileState.IN_LOBBY)) {
            MessagesLocale.PARTY_CANNOT_CREATE.send(player.getUniqueId());
            return;
        }
        profile.createParty();
    }

    @Command(name = "join", desc = "")
    public void join(@Sender Player player, Player target) {
        if (!joinable(player, target)) return;
        Party party = API.getProfile(target).getGameData().getParty();
        API.getProfile(player).getGameData().removeRequest(target.getUniqueId());
        party.accept(player.getUniqueId(), false);
    }

    @Command(name = "joinad", desc = "", hidden = true)
    public void joinad(@Sender Player player, Player target) {
        if (!joinable(player, target)) return;
        Party party = API.getProfile(target).getGameData().getParty();
        party.accept(player.getUniqueId(), party.isOpen());
    }

    private boolean joinable(Player player, Player target) {
        Party party = API.getProfile(target).getGameData().getParty();
        Profile profile = API.getProfile(player);
        if (profile.getGameData().getParty() != null) {
            MessagesLocale.PARTY_ALREADY_IN.send(player.getUniqueId());
            return false;
        }

        if (!profile.hasState(ProfileState.IN_LOBBY)) {
            MessagesLocale.PARTY_CANNOT_JOIN.send(player.getUniqueId());
            return false;
        }
        if (party == null) {
            MessagesLocale.PARTY_NOT_IN_PARTY.send(player.getUniqueId(), Placeholder.unparsed("player", target.getName()));
            return false;
        }
        if (!party.getLeader().equals(target.getUniqueId())) {
            MessagesLocale.PARTY_NOT_LEADER.send(player.getUniqueId(), Placeholder.unparsed("player", target.getName()));
            return false;
        }
        Request request = profile.getGameData().getRequests().get(target.getUniqueId());
        if (request instanceof PartyRequest) {
            return true;
        }
        if (!party.isOpen()) {
            MessagesLocale.PARTY_PRIVATE.send(player.getUniqueId(), Placeholder.unparsed("player", target.getName()));
            return false;
        }
        return true;
    }

    @Command(name = "disband", desc = "")
    public void disband(@Sender Player player) {
        API.getProfile(player).disband();
    }

    @Command(name = "leave", desc = "")
    public void leave(@Sender Player player) {
        API.getProfile(player).disband();
    }

    @Command(name = "info", desc = "")
    public void info(@Sender Player player) {
        Party party = API.getProfile(player).getGameData().getParty();
        if (party == null) {
            MessagesLocale.PARTY_NOT_IN.send(player.getUniqueId());
            return;
        }
        MessagesLocale.PARTY_INFO.send(player.getUniqueId(), TagResolver.resolver(
                Placeholder.unparsed("leader", party.getLeaderName()),
                Placeholder.unparsed("privacy", party.isOpen()
                        ? MessagesLocale.PARTY_PRIVACY_OPEN.getString()
                        : MessagesLocale.PARTY_PRIVACY_CLOSED.getString()),
                Placeholder.unparsed("party-max", String.valueOf(party.getMaxUsers())),
                Placeholder.unparsed("members", party.getUserNames()),
                Placeholder.unparsed("size", String.valueOf(party.getUsers().size()))));
    }

    @Command(name = "open", desc = "")
    public void open(@Sender Player player) {
        setOpen(player, true);
    }

    @Command(name = "close", desc = "")
    public void close(@Sender Player player) {
        setOpen(player, false);
    }

    private void setOpen(Player player, boolean open) {
        Party party = API.getProfile(player).getGameData().getParty();
        if (party == null) {
            MessagesLocale.PARTY_NOT_IN.send(player.getUniqueId());
            return;
        }
        if (!party.isLeader(player.getUniqueId())) {
            MessagesLocale.PARTY_NO_PERMISSION.send(player.getUniqueId());
            return;
        }
        party.setOpen(open);
        MessagesLocale messages = open ? MessagesLocale.PARTY_NOW_OPEN : MessagesLocale.PARTY_NOW_CLOSED;
        messages.send(player.getUniqueId());
    }

    @Command(name = "toggleduels", desc = "")
    public void toggleDuels(@Sender Player player) {
        Party party = API.getProfile(player).getGameData().getParty();
        if (party == null) {
            MessagesLocale.PARTY_NOT_IN.send(player.getUniqueId());
            return;
        }
        if (!party.isLeader(player.getUniqueId())) {
            MessagesLocale.PARTY_NO_PERMISSION.send(player.getUniqueId());
            return;
        }
        party.setDuelRequest(!party.isDuelRequest());
        MessagesLocale messages = party.isDuelRequest()
                ? MessagesLocale.PARTY_DUELS_ENABLED
                : MessagesLocale.PARTY_DUELS_DISABLED;
        messages.send(player.getUniqueId());
    }

    @Command(name = "duel", desc = "", usage = "<player>")
    public void duel(@Sender Player player, Player target) {
        Party party = API.getProfile(player).getGameData().getParty();
        if (party == null) {
            MessagesLocale.PARTY_NOT_IN.send(player.getUniqueId());
            return;
        }
        if (!party.isLeader(player.getUniqueId())) {
            MessagesLocale.PARTY_NO_PERMISSION.send(player.getUniqueId());
            return;
        }
        Party targetParty = API.getProfile(target).getGameData().getParty();
        if (targetParty == null) {
            MessagesLocale.PARTY_NOT_IN_PARTY.send(player.getUniqueId(), Placeholder.unparsed("player", target.getName()));
            return;
        }
        if (!targetParty.isLeader(target.getUniqueId())) {
            MessagesLocale.PARTY_NOT_LEADER.send(player.getUniqueId(), Placeholder.unparsed("player", target.getName()));
            return;
        }
        if (party.equals(targetParty) || !party.isDuelRequest() || !targetParty.isDuelRequest()) {
            MessagesLocale.YOU_CANT_SEND_DUEL.send(player.getUniqueId());
            return;
        }
        new KitSelectMenu(target, true).open(player);
    }

    @Command(name = "parties", desc = "")
    public void parties(@Sender Player player) {
        Party party = API.getProfile(player).getGameData().getParty();
        if (party == null) {
            MessagesLocale.PARTY_NOT_IN.send(player.getUniqueId());
            return;
        }
        if (!party.isLeader(player.getUniqueId())) {
            MessagesLocale.PARTY_NO_PERMISSION.send(player.getUniqueId());
            return;
        }
        if (!party.isDuelRequest()) {
            MessagesLocale.YOU_CANT_SEND_DUEL.send(player.getUniqueId());
            return;
        }
        new PartyDuelMenu(party).open(player);
    }

    @Command(name = "event", desc = "")
    public void event(@Sender Player player) {
        Party party = API.getProfile(player).getGameData().getParty();
        if (party == null) {
            MessagesLocale.PARTY_NOT_IN.send(player.getUniqueId());
            return;
        }
        if (!party.isLeader(player.getUniqueId())) {
            MessagesLocale.PARTY_NO_PERMISSION.send(player.getUniqueId());
            return;
        }
        if (party.getUsers().size() < 2) {
            MessagesLocale.PARTY_NOT_ENOUGH_MEMBERS.send(player.getUniqueId());
            return;
        }
        new PartyEventsMenu(party).open(player);
    }

    @Command(name = "invite", desc = "", usage = "<player>")
    public void invite(@Sender Player player, Player target) {
        Profile targetProfile = API.getProfile(target);
        Profile profile = API.getProfile(player);
        Party party = profile.getGameData().getParty();

        if (player == target) {
            MessagesLocale.PARTY_INVITE_OWN.send(player.getUniqueId());
            return;
        }

        if (party == null) {
            Party createdParty = profile.createParty();
            party = (createdParty == null) ? profile.getGameData().getParty() : createdParty;
        }

        if (!party.getLeader().equals(player.getUniqueId())) {
            MessagesLocale.PARTY_NO_PERMISSION.send(player.getUniqueId());
            return;
        }

        if (!targetProfile.getSettingData().isAllowParty()) {
            MessagesLocale.PARTY_DISABLED.send(player.getUniqueId());
            return;
        }

        if (targetProfile.getGameData().getParty() != null) {
            MessagesLocale.PARTY_ALREADY_PARTY.send(player.getUniqueId(),
                    Placeholder.unparsed("player", target.getName()));
            return;
        }

        if (profile.getGameData().getRequests().contains(player.getUniqueId()) ||
                targetProfile.getGameData().getRequests().contains(player.getUniqueId())) {
            MessagesLocale.PARTY_ALREADY_SENT.send(player.getUniqueId(),
                    Placeholder.unparsed("player", target.getName()));
            return;
        }

        if (party.getUsers().size() > party.getMaxUsers()) {
            MessagesLocale.PARTY_MAX_SIZE.send(player.getUniqueId());
            return;
        }

        party.invite(target.getUniqueId());
        MessagesLocale.PARTY_INVITED.send(player.getUniqueId(),
                Placeholder.unparsed("player", target.getName()));
    }

    @Command(name = "accept", desc = "", usage = "<player>")
    public void accept(@Sender Player player, Player target) {
        Profile profile = API.getProfile(player);
        if (!profile.getState().equals(ProfileState.IN_LOBBY))
            return;

        if (profile.getGameData().getParty() != null) {
            MessagesLocale.PARTY_ALREADY_IN.send(player.getUniqueId());
            return;
        }

        Request request = profile.getGameData().getRequests().get(target.getUniqueId());
        if (request instanceof PartyRequest partyRequest) {
            partyRequest.getParty().accept(player.getUniqueId(), false);
        }
    }

    @Command(name = "kick", desc = "", usage = "<player>")
    public void kick(@Sender Player player, Player target) {
        Party party = API.getProfile(target).getGameData().getParty();
        if (party == null || !party.getLeader().equals(player.getUniqueId())) {
            MessagesLocale.PARTY_NOT_IN_SAME_PARTY.send(player.getUniqueId(),
                    Placeholder.unparsed("player", player.getName()));
            return;
        }

        party.kick(target.getUniqueId());
    }

    @Command(name = "transfer", desc = "", usage = "<player>")
    public void transfer(@Sender Player player, Player target) {
        if (player == target) {
            MessagesLocale.PARTY_TRANSFER_OWN.send(player.getUniqueId());
            return;
        }

        Party party = API.getProfile(player).getGameData().getParty();
        Party targetParty = API.getProfile(target).getGameData().getParty();

        if (party == null) {
            MessagesLocale.PARTY_NOT_IN.send(player.getUniqueId());
            return;
        }
        if (!party.equals(targetParty)) {
            MessagesLocale.PARTY_NOT_IN_SAME_PARTY.send(player.getUniqueId(),
                    Placeholder.unparsed("player", target.getName()));
            return;
        }
        if (!party.getLeader().equals(player.getUniqueId())) {
            MessagesLocale.PARTY_NO_PERMISSION.send(player.getUniqueId());
            return;
        }

        party.transfer(player, target);
    }

    @Command(name = "advertise", desc = "")
    @Require("neptune.party.advertise")
    public void advertise(@Sender Player player) {
        Party party = API.getProfile(player).getGameData().getParty();
        if (party == null) {
            MessagesLocale.PARTY_NOT_IN.send(player.getUniqueId());
            return;
        }
        if (!party.getLeader().equals(player.getUniqueId())) {
            MessagesLocale.PARTY_NO_PERMISSION.send(player.getUniqueId());
            return;
        }

        party.advertise();
    }
}
