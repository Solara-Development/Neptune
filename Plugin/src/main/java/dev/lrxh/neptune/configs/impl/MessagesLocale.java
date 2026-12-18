package dev.lrxh.neptune.configs.impl;

import dev.lrxh.neptune.configs.ConfigService;
import dev.lrxh.neptune.configs.impl.handler.DataType;
import dev.lrxh.neptune.configs.impl.handler.IDataAccessor;
import dev.lrxh.neptune.utils.ConfigFile;
import dev.lrxh.neptune.utils.PlayerUtil;
import lombok.Getter;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Getter
public enum MessagesLocale implements IDataAccessor {
    CANT_DO_THIS_NOW("CANT_DO_THIS_NOW", DataType.STRING_LIST,
            "&cYou can't do this right now!"),
    CANT_DO_THIS_HERE("CANT_DO_THIS_HERE", DataType.STRING_LIST,
            "&cYou can't do this here!"),
    NO_PERMISSION("NO_PERMISSION", DataType.STRING,
            "&cYou do not have permission to do this."),
    MISSING_ARGUMENT("MISSING_ARGUMENT", DataType.STRING,
            "Missing argument for: <command>"),
    MATCH_YOU("MATCH.YOU", DataType.STRING, "You"),
    MATCH_OPPONENT_TEAM("MATCH.OPPONENT_TEAM", DataType.STRING, "Opponent Team"),
    MATCH_DEATH_DISCONNECT("MATCH.DEATH.DISCONNECT", DataType.STRING_LIST, "<player> &7disconnected"),
    MATCH_DEATH_KILLED("MATCH.DEATH.KILLED", DataType.STRING_LIST, "<player> &7was killed by <killer>"),
    MATCH_DEATH_DIED("MATCH.DEATH.DIED", DataType.STRING_LIST, "<player> &7died"),
    MATCH_DEATH_VOID("MATCH.DEATH.VOID", DataType.STRING_LIST,
            "<player> &7fell into the void while fighting <killer>"),
    QUEUE_JOIN("QUEUE.JOIN", DataType.STRING_LIST, "&7(&bDuels&7) Joined Queue"),
    QUEUE_LEAVE("QUEUE.LEAVE", DataType.STRING_LIST, "&7(&bDuels&7) Left queue"),
    QUEUE_ACTION_BAR("QUEUE.ACTION_BAR", DataType.STRING, "&7<kit> 1v1 &8| &a<time>"),
    QUEUE_REPEAT("QUEUE.REPEAT.MESSAGE", DataType.STRING_LIST, "&aSearching for other players in queue..."),
    QUEUE_REPEAT_TOGGLE("QUEUE.REPEAT.TOGGLE", DataType.BOOLEAN, "true"),
    QUEUE_NO_ARENAS("QUEUE.NO_ARENAS", DataType.STRING_LIST,
            "&cNo arenas were found!"),
    MATCH_STARTED("MATCH.STARTED", DataType.STRING_LIST, "&aMatch Started!"),
    ROUND_STARTED("MATCH.ROUND.STARTED", DataType.STRING_LIST, "&aRound Started!"),
    MATCH_FOUND("MATCH.FOUND", DataType.STRING_LIST, " ", "&a&lMatch Found!", " ", "&fKit: &a<kit>",
            "&fOpponent: &a<opponent>", "&fPing: &b<opponent-ping>", "&fOpponent Elo: &a<opponent-elo>", "",
            " "),
    MATCH_STARTING("MATCH.START.TIMER", DataType.STRING_LIST, "&fMatch starting in &b<timer>&f..."),
    MATCH_STARTING_TITLE_HEADER("MATCH.STARTING.TITLE-HEADER", DataType.STRING, "&e<countdown-time>"),
    MATCH_OUT_OF_BOUNDS_TITLE_HEADER("MATCH.OUT_OF_BOUNDS.TITLE-HEADER", DataType.STRING,
            "&cYOU ARE OUT OF BOUNDS!"),
    MATCH_OUT_OF_BOUNDS_TITLE_FOOTER("MATCH.OUT_OF_BOUNDS.TITLE-FOOTER", DataType.STRING,
            "&cYou will start taking damage!"),
    RANKUP_TITLE_HEADER("RANKUP.TITLE-HEADER", DataType.STRING, "&b&lPROMOTED!"),
    RANKUP_TITLE_FOOTER("RANKUP.TITLE-FOOTER", DataType.STRING, "&7You are now in &f<division>&7!"),
    RANKUP_MESSAGE("RANKUP.MESSAGE", DataType.STRING_LIST,
            "&aCongratulations! &7You've been promoted to &f<division>&7."),
    MATCH_STARTING_TITLE_FOOTER("MATCH.STARTING.TITLE-FOOTER", DataType.STRING, ""),
    PARKOUR_CHECKPOINT("MATCH.PARKOUR.CHECKPOINT", DataType.STRING_LIST,
            "&a<player> finished checkpoint <checkpoint> in <time>!"),
    PARKOUR_END("MATCH.PARKOUR.END", DataType.STRING_LIST, "&a<player> finished the parkour in <time>!"),
    ROUND_STARTING("MATCH.ROUND.START.TIMER", DataType.STRING_LIST, "&fRound starting in &b<timer>&f..."),
    MATCH_START_TITLE_HEADER("MATCH.START.TITLE-HEADER", DataType.STRING, "&aFight!"),
    MATCH_START_TITLE_FOOTER("MATCH.START.TITLE-FOOTER", DataType.STRING, ""),
    MATCH_WINNER_TITLE_HEADER("MATCH.WINNER.TITLE-HEADER", DataType.STRING, "&aVICTORY!"),
    MATCH_WINNER_TITLE_FOOTER("MATCH.WINNER.TITLE-FOOTER", DataType.STRING, "&a<player> &fwon the match!"),

    MATCH_LOSER_TITLE_HEADER("MATCH.LOSER.TITLE-HEADER", DataType.STRING, "&cDEFEAT!"),
    MATCH_LOSER_TITLE_FOOTER("MATCH.LOSER.TITLE-FOOTER", DataType.STRING, "&a<player> &fwon the match!"),

    MATCH_COMMA("MATCH.COMMA", DataType.STRING, "&7, "),
    MATCH_END_DETAILS_SOLO("MATCH.END_DETAILS_MESSAGE.SOLO", DataType.STRING_LIST,
            " ",
            "&bMatch Results:",
            "&aWinner: &e<winner> &7| &cLoser: &e<loser>",
            " "),
    MATCH_END_DETAILS_DUEL("MATCH.END_DETAILS_MESSAGE.DUEL", DataType.STRING_LIST,
            " ",
            "&bMatch Results:",
            "&aWinner: &e<winner> &7| &cLoser: &e<loser>",
            " "),
    MATCH_END_DETAILS_TEAM("MATCH.END_DETAILS_MESSAGE.TEAM", DataType.STRING_LIST,
            " ",
            "&bMatch Results:",
            "&aWinners: &e<winners>",
            "&cLosers: &e<losers>",
            " "),
    MATCH_END_DETAILS_FFA("MATCH.END_DETAILS_MESSAGE.FFA", DataType.STRING_LIST,
            "",
            "&f&l<winner> &b&lwon the FFA match!",
            " "),
    MATCH_RESPAWN_TIMER("MATCH.RESPAWN_TIMER", DataType.STRING_LIST, "&fRespawning in &b<timer>&f..."),
    MATCH_RESPAWNED("MATCH.RESPAWNED", DataType.STRING_LIST, "&aRespawned!"),
    MATCH_RESPAWN_TITLE_HEADER("MATCH.RESPAWN_TITLE.HEADER", DataType.STRING, "&fRespawning in &b<timer>&f..."),
    MATCH_RESPAWN_TITLE_FOOTER("MATCH.RESPAWN_TITLE.FOOTER", DataType.STRING, ""),
    MATCH_PLAY_AGAIN_ENABLED("MATCH.PLAY_AGAIN.ENABLED", DataType.BOOLEAN, "true"),
    MATCH_PLAY_AGAIN("MATCH.PLAY_AGAIN.MESSAGE", DataType.STRING, "&bDo you want to play again? <play-again><hover:show_text:'&aClick to play again!'><green>(Click here)</hover></play-again>"),
    MATCH_COMBO_MESSAGE_ENABLE("MATCH.COMBO_MESSAGE.ENABLE", DataType.BOOLEAN, "true"),
    MATCH_COMBO_MESSAGE_5("MATCH.COMBO_MESSAGE.5COMBO", DataType.STRING_LIST, "&a5 COMBO!"),
    MATCH_COMBO_MESSAGE_10("MATCH.COMBO_MESSAGE.10COMBO", DataType.STRING_LIST, "&e10 COMBO!"),
    MATCH_COMBO_MESSAGE_20("MATCH.COMBO_MESSAGE.20COMBO", DataType.STRING_LIST, "&c!!!20 COMBO!!!"),
    MATCH_BED_STATUS_NOT_BROKEN("MATCH.BED_STATUS.NOT_BROKEN", DataType.STRING, "&a✔"),
    MATCH_BED_STATUS_BROKEN("MATCH.BED_STATUS.BROKEN", DataType.STRING, "&c<members-left>"),
    MATCH_BOXING_COMBO_PLACEHOLDER("MATCH.COMBO_PLACEHOLDER", DataType.STRING, "&e(<combo> Combo)"),
    MATCH_BOXING_COMBO_NO_COMBO_PLACEHOLDER("MATCH.COMBO_NO_COMBO_PLACEHOLDER", DataType.STRING, ""),
    MATCH_BOXING_HIT_DIFFERENCE_HIGHER("MATCH.HIT_DIFFERENCE_PLACEHOLDER.HIGHER", DataType.STRING,
            "&a(<hit-difference> Hits)"),
    MATCH_BOXING_HIT_DIFFERENCE_EQUAL("MATCH.HIT_DIFFERENCE_PLACEHOLDER.EQUAL", DataType.STRING,
            "&e(<hit-difference> Hits)"),
    MATCH_BOXING_HIT_DIFFERENCE_LOWER("MATCH.HIT_DIFFERENCE_PLACEHOLDER.LOWER", DataType.STRING,
            "&c(<hit-difference> Hits)"),
    MATCH_BUILD_LIMIT("MATCH.BUILD_LIMIT", DataType.STRING_LIST, "&cYou have reached the build limit!"),
    KIT_EDITOR_START("KIT_EDITOR.START", "This is sent when the player starts editing a kit.", DataType.STRING_LIST,
            "&bOpen your Inventory to edit layout!",
            "&bYou can use &f/kiteditor reset <kit> &bto reset the kit!"),
    KIT_EDITOR_STOP("KIT_EDITOR.STOP", "This is sent when the player finishes editing a kit.", DataType.STRING_LIST,
            "&aKit layout has been saved."),
    KIT_EDITOR_RESET("KIT_EDITOR.RESET", "This is sent when the player resets a kit.", DataType.STRING_LIST,
            "&aKit has been reset."),
    DUEL_REQUEST_RECEIVER("DUEL.SENT", DataType.STRING_LIST, " ",
            "&bDuel Request",
            " ",
            "&fSender: &a<sender>",
            "&fKit: &a<kit>",
            "&fArena: &a<arena>",
            "&fRounds: &b<rounds>",
            " ",
            "<accept><hover:show_text:'&aClick to accept duel request'>&a&l(ACCEPT)</hover></accept> <deny><hover:show_text:'&cClick to deny duel request'>&a&l(DENY)</hover></deny>"),
    DUEL_REQUEST_SENDER("DUEL.SENDER", DataType.STRING_LIST, " ",
            "&bDuel Request Sent",
            " ",
            "&fReceiver: &a<receiver>",
            "&fKit: &a<kit>",
            "&fArena: &a<arena>",
            "&fRounds: &b<rounds>",
            " "),
    DUEL_DENY_SENDER("DUEL.SENDER_DENY", DataType.STRING_LIST, "&cDuel Denied."),
    DUEL_DENY_RECEIVER("DUEL.RECEIVER_DENY", DataType.STRING_LIST, "&cYour duel to &c<player> &cwas denied."),
    DUEL_ALREADY_SENT("DUEL.ALREADY_SENT", DataType.STRING, "&cYou have already sent <player> a duel request."),
    DUEL_EXPIRED("DUEL.EXPIRED", DataType.STRING_LIST, "&cYour duel request to <player> has expired."),
    DUEL_NOT_ONLINE("DUEL.NOT_ONLINE", DataType.STRING_LIST, "&cPlayer isn't online!"),
    YOU_CANT_SEND_DUEL("DUEL.YOU_CANT_SEND_DUEL", DataType.STRING_LIST, "&cYou can't send duel requests right now!"),
    CANT_DUEL_SELF("DUEL.CANT_DUEL_SELF", DataType.STRING_LIST, "&cYou can't duel yourself!"),
    PLAYER_CANT_ACCEPT_DUEL("DUEL.PLAYER_CANT_ACCEPT_DUEL", DataType.STRING_LIST,
            "&cPlayer can't accept duel requests!"),
    YOU_DONT_HAVE_DUEL_REQUEST("DUEL.YOU_DONT_HAVE_DUEL_REQUEST", DataType.STRING_LIST,
            "&cYou don't have any duel request from this player!"),
    DUEL_REQUEST_COULDNT_BE_ACCEPTED("DUEL.REQUEST_COULDNT_BE_ACCEPTED", DataType.STRING_LIST,
            "&cDuel request couldn't be accepted!"),

    REMATCH_REQUEST_RECEIVER("REMATCH.SENT", DataType.STRING_LIST, " ",
            "&e&lRematch Request",
            "&eYou have received a rematch request from &a<sender>&e.",
            " ",
            "<accept><hover:show_text:'&aClick to accept rematch request'>&a&l(ACCEPT)</hover></accept> <deny><hover:show_text:'&cClick to deny rematch request'>&a&l(DENY)</hover></deny>"),
    REMATCH_REQUEST_SENDER("REMATCH.SENDER", DataType.STRING_LIST, " ",
            "&e&lRematch Request Sent",
            "&eYou have sent a rematch request to &a<receiver>&e.",
            " "),
    REMATCH_EXPIRED("REMATCH.EXPIRED", DataType.STRING_LIST, "&cYour rematch request to <player> has expired."),
    SPECTATE_START("MATCH.SPECTATE.START", DataType.STRING_LIST, "&b<player> &fstarted spectating match."),
    MATCH_FORFEIT("MATCH.FORFEIT", DataType.STRING_LIST, "&cSomeone rage quit"),
    SPECTATE_STOP("MATCH.SPECTATE.STOP", DataType.STRING_LIST, "&b<player> &fstopped spectating match."),
    SPECTATE_NOT_ALLOWED("MATCH.SPECTATE.SPECTATE_NOT_ALLOWED", DataType.STRING_LIST,
            "&c<player> has spectating disabled."),
    SPECTATE_LEAVE_IN_PARTY("MATCH.SPECTATE.SPECTATE_LEAVE_IN_PARTY", DataType.STRING,
            "&cYou are not allowed to leave spectating mode while being in a party!"),
    SPECTATE_PERMISSION_FLAG("MATCH.SPECTATE.NO_PERMISSION_FLAG", DataType.STRING_LIST,
            "&cYou don't have permission to use this flag!"),
    SPECTATE_SELF("MATCH.SPECTATE.SELF", DataType.STRING_LIST,
            "&cYou can't spectate yourself!"),
    SPECTATE_IN_MATCH("MATCH.SPECTATE.IN_MATCH", DataType.STRING_LIST,
            "&cYou can't spectate while in a match!"),
    SPECTATE_TARGET_NOT_IN_MATCH("MATCH.SPECTATE.TARGET_NOT_IN_MATCH", DataType.STRING_LIST,
            "&cPlayer isn't in a match!"),
    SPECTATE_STARTED("MATCH.SPECTATE.STARTED", DataType.STRING_LIST,
            "&bYou are now spectating &f<player>&b."),
    SPECTATE_STARTED_SILENT("MATCH.SPECTATE.START.SILENT", DataType.STRING_LIST,
            "&bYou silently started spectating &f<player>&b."),
    ERROR_MESSAGE("ERROR_MESSAGE", DataType.STRING, "&c<error>"),
    JOIN_MESSAGE("JOIN_MESSAGE", DataType.STRING, "&8[&a+&8] &7<player> &7joined"),
    LEAVE_MESSAGE("LEAVE_MESSAGE", DataType.STRING, "&8[&c-&8] &7<player> &7left"),
    PARTY_CREATE("PARTY.CREATE", DataType.STRING_LIST, "&aCreated party!"),
    PARTY_DISBANDED("PARTY.DISBANDED", DataType.STRING_LIST, "&cParty has been disbanded."),
    PARTY_INVITE_CONFIRM("PARTY.INVITE.CONFIRM", DataType.STRING_LIST,
            "&bRight click &f<player> again to send a party invite."),
    PARTY_INVITED("PARTY.INVITED", DataType.STRING_LIST, "&f<player> &bhas been invited to the party!"),
    PARTY_NOT_IN("PARTY.NOT_IN", DataType.STRING_LIST, "&cYou are not in a party."),
    PARTY_NOT_IN_PARTY("PARTY.NOT_IN_PARTY", DataType.STRING_LIST, "&c<player> isn't in a party."),
    PARTY_NOT_LEADER("PARTY.NOT_LEADER", DataType.STRING_LIST, "&cPlayer <player> isn't a leader of a party."),
    PARTY_PRIVATE("PARTY.PRIVATE", DataType.STRING_LIST, "&cThis party is private."),
    PARTY_NOT_IN_SAME_PARTY("PARTY.NOT_IN_SAME_PARTY", DataType.STRING_LIST, "&c<player> isn't in your party."),
    PARTY_JOINED("PARTY.JOINED", DataType.STRING_LIST, "&f<player> &bjoined the party!"),
    PARTY_JOINED_FROM_ADVERTISEMENT("PARTY.JOINED_FROM_ADVERTISEMENT", DataType.STRING_LIST,
            "&f<player> &bjoined the party from the advertisement!"),
    PARTY_INVITATION("PARTY.INVITATION", DataType.STRING_LIST,
            "&bYou have been invited to &f<leader>&b's party <accept><hover:show_text:'Click to join party'><green>(ACCEPT)</hover></accept>"),
    PARTY_INVITE_OWN("PARTY.INVITE_OWN", DataType.STRING_LIST, "&cYou can't invite yourself to the party."),
    PARTY_TRANSFER_OWN("PARTY.TRANSFER", DataType.STRING_LIST, "&cYou can't transfer a party to yourself."),
    PARTY_NO_PERMISSION("PARTY.NO_PERMISSION", DataType.STRING_LIST, "&cYou do not have permission to do this."),
    PARTY_DISABLED("PARTY.DISABLED", DataType.STRING_LIST, "&c<player> has party requests disabled!"),
    PARTY_ALREADY_IN("PARTY.ALREADY_IN", DataType.STRING_LIST, "&cYou are already in a party."),
    PARTY_ALREADY_SENT("PARTY.ALREADY_SENT", DataType.STRING_LIST, "&cYou have already sent <player> a party request."),
    PARTY_ALREADY_PARTY("PARTY.ALREADY_IN_PARTY", DataType.STRING_LIST, "&c<player> is already in a party."),
    PARTY_TRANSFER("PARTY.TRANSFER.MEMBERS", DataType.STRING_LIST,
            "&f<leader> &btransferred the party to &f<target>&b."),
    PARTY_ADVERTISE_MESSAGE("PARTY.ADVERTISE.MESSAGE", DataType.STRING_LIST,
            "&d&l[AD] &r&f<leader> &6wants you in their party! <join><hover:show_text:'&aClick to join their party'>&a(JOIN)</hover></join>"),
    PARTY_KICK("PARTY.KICK", DataType.STRING_LIST, "&f<player> &bhas been kicked from the party."),
    PARTY_CANNOT_CREATE("PARTY.CANNOT_CREATE", DataType.STRING_LIST, "&cYou can only create a party while in lobby!"),
    PARTY_CANNOT_JOIN("PARTY.CANNOT_JOIN", DataType.STRING_LIST, "&cYou can only join a party while in lobby!"),
    PARTY_LEFT("PARTY.LEFT", DataType.STRING_LIST, "&f<player> &bhas left the party."),
    PARTY_PRIVACY_OPEN("PARTY.PRIVACY.OPEN", DataType.STRING, "Open"),
    PARTY_PRIVACY_CLOSED("PARTY.PRIVACY.CLOSED", DataType.STRING, "Closed"),
    PARTY_INFO("PARTY.INFO", DataType.STRING_LIST,
            " ",
            "&7&m------------------------------------------------",
            "&fPrivacy: &b<privacy>",
            "&fLeader: &b<leader>",
            "&fSize: &b<size>/<party-max>",
            "&fMembers: &b<members>",
            "&7&m------------------------------------------------"),
    PARTY_MAX_SIZE("PARTY.MAX_SIZE_REACHED", DataType.STRING_LIST, "&cYou have reached max party size"),
    PARTY_MAX_SIZE_SETTING("PARTY.MAX_SIZE_SETTING_REACHED", DataType.STRING_LIST, "&cThis party can only have a size limit of <max> players!"),
    PARTY_NOT_ENOUGH_MEMBERS("PARTY.NOT_ENOUGH_MEMBERS", DataType.STRING_LIST,
            "&cYou need at least 2 players to start a party event."),
    PARTY_HELP("PARTY.HELP", "Message sent on /party help", DataType.STRING_LIST,
            "&bParty Help",
            " ",
            "&b/party create",
            "&b/party invite <player>",
            "&b/party disband",
            "&b/party leave",
            "&b/party kick <player>",
            "&b/party join <player>",
            "&b/party transfer <player>",
            "&b/party info",
            "&b/party open",
            "&b/party close",
            "&b/party toggleduels",
            "&b/party duel <player>",
            "&b/party parties",
            "&b/party event",
            "&b/party advertise",
            "&b/party chat <message>",
            "&b/pc <message>",
            "&b/pc &7(toggle party chat)",
            " "),
    PARTY_EXPIRED("PARTY.EXPIRED", DataType.STRING_LIST, "&cYour party request to &c<player> &chas expired."),
    PARTY_CHAT_FORMAT("PARTY.CHAT_FORMAT", DataType.STRING, "&9[Party] &f<player>: &7<message>"),
    PARTY_CHAT_NOT_IN_PARTY("PARTY.CHAT_NOT_IN_PARTY", DataType.STRING_LIST, "&cYou are not in a party."),
    PARTY_CHAT_TOGGLE_ON("PARTY.CHAT_TOGGLE_ON", DataType.STRING_LIST, "&aParty chat enabled. &7Your messages will be sent to party chat."),
    PARTY_CHAT_TOGGLE_OFF("PARTY.CHAT_TOGGLE_OFF", DataType.STRING_LIST, "&cParty chat disabled. &7Your messages will be sent to public chat."),
    PARTY_NOW_OPEN("PARTY.NOW_OPEN", DataType.STRING_LIST, "&aParty is now open! Players can join without an invite."),
    PARTY_NOW_CLOSED("PARTY.NOW_CLOSED", DataType.STRING_LIST, "&cParty is now closed. An invite is required to join."),
    PARTY_DUELS_ENABLED("PARTY.DUELS.ENABLED", DataType.STRING_LIST, "&aParty duel requests are now enabled!"),
    PARTY_DUELS_DISABLED("PARTY.DUELS.DISABLED", DataType.STRING_LIST, "&cParty duel requests are now disabled!"),
    START_FOLLOW("FOLLOW.STARTED", DataType.STRING_LIST, "&bStarted following &f<player>"),
    STOP_FOLLOWING("FOLLOW.STOPPED", DataType.STRING_LIST, "&cStopped following <player>"),
    NOT_ONLINE("NOT_ONLINE", DataType.STRING_LIST, "&c<player> isn't online!"),
    CANT_BREAK_OWN_BED("CANT.BREAK_OWN_BED", DataType.STRING_LIST, "&cYou can't break your own bed!"),
    BED_BREAK_TITLE("BEDWARS.OWN_BREAK.TITLE", DataType.STRING, "&cBED DESTROYED!"),
    BED_BREAK_FOOTER("BEDWARS.OWN_BREAK.FOOTER", DataType.STRING, "&fYou will no longer respawn!"),
    BLUE_BED_BROKEN_MESSAGE("BEDWARS.BLUE_BREAK.MESSAGE", DataType.STRING, "&9Blue Bed &7was broken by <player>"),
    RED_BED_BROKEN_MESSAGE("BEDWARS.RED_BREAK.MESSAGE", DataType.STRING, "&cRed Bed &7was broken by <player>"),
    MATCH_ENDERPEARL_COOLDOWN_ON_GOING("MATCH.ENDERPEARL_COOLDOWN.ON_GOING", DataType.STRING_LIST,
            "&cEnderpearl cooldown&7: &e<time>s"),
    FFA_KILLSTREAK_ANNOUNCE_RULES("FFA.KILLSTREAK_RULES",
            "Rules: 5,10,15 (exact); >5 (above); <5 (below); +5 (every 5 kills). Multiple rules separated by ,",
            DataType.STRING, "+5"),
    FFA_KILL_ANNOUNCE("FFA.KILL_ANNOUNCE", DataType.STRING_LIST,
            "&b⚔ &b<player> &fwas killed by &b<killer>",
            "&b⚔ &b<player> &fwas 360 no-scoped by &b<killer>",
            "&b⚔ &b<player> &fwas diddled by &b<killer>",
            "&b⚔ &b<player> &fwas sent a j*b application by &b<killer>"),
    FFA_KILLSTREAK_ANNOUNCE_ENABLED("FFA.KILLSTREAK_ANNOUNCE.ENABLED", DataType.BOOLEAN, "false"),
    IN_MATCH_BLOCKED_COMMAND_MESSAGE("IN_MATCH_BLOCKED_COMMAND", DataType.STRING_LIST, "&cThis command is blocked while in a match!"),
    FFA_KILLSTREAK_ANNOUNCE_MESSAGE("FFA.KILLSTREAK_ANNOUNCE.MESSAGE", DataType.STRING_LIST,
            " ", "&b<player> &fis now on a &b&l<killstreak> KILLSTREAK!", " "),

    CUSTOM_KIT_NO_PERMISSION("CUSTOM_KIT.NO_PERMISSION", DataType.STRING_LIST, "&cYou don't have permission to create custom kits."),
    CUSTOM_KIT_MAX("CUSTOM_KIT.MAX", DataType.STRING_LIST, "&cYou reached the max amount of custom kits."),
    CUSTOM_KIT_NO_KITS("CUSTOM_KIT.NO_KITS", DataType.STRING_LIST, "&cYou don't have any custom kits yet."),
    CUSTOM_KIT_CREATE_PROMPT("CUSTOM_KIT.CREATE_PROMPT", DataType.STRING_LIST, "&aType a name for your kit in chat (or 'cancel')."),
    CUSTOM_KIT_CREATE_FAIL("CUSTOM_KIT.CREATE_FAIL", DataType.STRING_LIST, "&cCouldn't create kit (duplicate name or limit reached)."),
    CUSTOM_KIT_CREATED("CUSTOM_KIT.CREATED", DataType.STRING_LIST, "&aCreated custom kit &b<kit>&a."),
    CUSTOM_KIT_DELETE_CONFIRM("CUSTOM_KIT.DELETE_CONFIRM", DataType.STRING_LIST, "&cShift-click to confirm deletion."),
    CUSTOM_KIT_DELETED("CUSTOM_KIT.DELETED", DataType.STRING_LIST, "&aDeleted kit."),
    CUSTOM_KIT_HEALTH_PROMPT("CUSTOM_KIT.HEALTH_PROMPT", DataType.STRING_LIST, "&aType the health value in chat (1-40, or 'cancel')."),
    CUSTOM_KIT_HEALTH_RANGE("CUSTOM_KIT.HEALTH_RANGE", DataType.STRING_LIST, "&cHealth must be between 1 and 40."),
    CUSTOM_KIT_HEALTH_INVALID("CUSTOM_KIT.HEALTH_INVALID", DataType.STRING_LIST, "&cInvalid number."),
    CUSTOM_KIT_HEALTH_SET("CUSTOM_KIT.HEALTH_SET", DataType.STRING_LIST, "&aSet health to <health>."),
    CUSTOM_KIT_CANCELLED("CUSTOM_KIT.CANCELLED", DataType.STRING_LIST, "&cCancelled."),
    CUSTOM_KIT_CANT_ENCHANT("CUSTOM_KIT.CANT_ENCHANT", DataType.STRING_LIST, "&cThis item can't be enchanted."),
    CUSTOM_KIT_CANT_STACK("CUSTOM_KIT.CANT_STACK", DataType.STRING_LIST, "&cThis item can't be stacked."),
    CUSTOM_KIT_ENCHANT_APPLIED("CUSTOM_KIT.ENCHANT_APPLIED", DataType.STRING_LIST, "&aApplied <enchant> <level>."),
    CUSTOM_KIT_NOT_LOBBY("CUSTOM_KIT.NOT_LOBBY", DataType.STRING_LIST, "&cYou can only use this in the lobby."),
    CUSTOM_KIT_CANT_HOST("CUSTOM_KIT.CANT_HOST", DataType.STRING_LIST, "&cYou can't host a kit right now."),
    CUSTOM_KIT_HOST_NEED_ARENA("CUSTOM_KIT.HOST_NEED_ARENA", DataType.STRING_LIST, "&cSelect at least one arena for this kit first."),
    CUSTOM_KIT_UNAVAILABLE("CUSTOM_KIT.UNAVAILABLE", DataType.STRING_LIST, "&cThat kit is no longer available."),
    CUSTOM_KIT_JOIN_OWN("CUSTOM_KIT.JOIN_OWN", DataType.STRING_LIST, "&cYou can't join your own kit."),
    CUSTOM_KIT_JOIN_CANT("CUSTOM_KIT.JOIN_CANT", DataType.STRING_LIST, "&cYou can't join a match right now."),
    CUSTOM_KIT_HOST_UNAVAILABLE("CUSTOM_KIT.HOST_UNAVAILABLE", DataType.STRING_LIST, "&cThe host is no longer available."),
    CUSTOM_KIT_NO_ARENA("CUSTOM_KIT.NO_ARENA", DataType.STRING_LIST, "&cNo arena available for that kit."),
    CUSTOM_KIT_HOST_NO_ARENA("CUSTOM_KIT.HOST_NO_ARENA", DataType.STRING_LIST, "&cYour hosted match couldn't start: no arena available."),
    EVENT_ALREADY_ACTIVE("EVENT.ALREADY_ACTIVE", DataType.STRING_LIST, "&cAn event is already ongoing!"),
    EVENT_COOLDOWN("EVENT.COOLDOWN", DataType.STRING_LIST, "&cYou must wait &e<time>s &cbefore starting another event."),
    EVENT_ANNOUNCE("EVENT.ANNOUNCE", DataType.STRING_LIST, "&7(&bEvent&7) &f<type> &7is starting! <join>&a[Click here to join!]</join>"),
    EVENT_JOIN("EVENT.JOIN", DataType.STRING_LIST, "&7(&bEvent&7) &aYou joined the &f<type> &aevent!"),
    EVENT_ALREADY_JOINED("EVENT.ALREADY_JOINED", DataType.STRING_LIST, "&cYou already joined this event!"),
    EVENT_NOT_ACTIVE("EVENT.NOT_ACTIVE", DataType.STRING_LIST, "&cThere is no active event right now."),
    EVENT_STARTED("EVENT.STARTED", DataType.STRING_LIST, "&7(&bEvent&7) &fEvent has started with &b<players> &fplayers!"),
    EVENT_ENDED("EVENT.ENDED", DataType.STRING_LIST, "&7(&bEvent&7) &fThe event has ended!"),
    EVENT_WINNER("EVENT.WINNER", DataType.STRING_LIST, "&7(&bEvent&7) &f<winner> &awon the &f<type> &aevent!"),
    EVENT_FULL("EVENT.FULL", DataType.STRING_LIST, "&cThe event is full!"),
    EVENT_CANCELLED("EVENT.CANCELLED", DataType.STRING_LIST, "&cThe event was cancelled due to not enough players."),
    EVENT_ROUND_RESULT("EVENT.ROUND_RESULT", DataType.STRING_LIST, "&7(&bEvent&7) &f<winner> &7defeated &f<loser> &7in round &b<round>!"),
    EVENT_INFO_MESSAGE("EVENT.INFO_MESSAGE", DataType.STRING_LIST,
            "&f&lEvent Info",
            " ",
            "&fType: &b<type>",
            "&fKit: &b<kit>",
            "&fPlayers: &b<players>",
            "&fRound: &b<round>",
            "&fState: &7<state>"),
    EVENT_ACTION_BAR("EVENT.ACTION_BAR", DataType.STRING, "&f<type> &7| &aStarting in &b<time>s &7| &fPlayers: &b<players>"),
    EVENT_FORCE_START_NOT_OWNER("EVENT.FORCE_START_NOT_OWNER", DataType.STRING_LIST, "&cOnly the player who started the event can force-start it.");

    private final String path;
    private final String comment;
    private final List<String> defaultValue = new ArrayList<>();
    private final DataType dataType;

    MessagesLocale(String path, @Nullable String comment, DataType dataType, String... defaultValue) {
        this.path = path;
        this.comment = comment;
        this.defaultValue.addAll(Arrays.asList(defaultValue));
        this.dataType = dataType;
    }

    MessagesLocale(String path, DataType dataType, String... defaultValue) {
        this.path = path;
        this.comment = null;
        this.defaultValue.addAll(Arrays.asList(defaultValue));
        this.dataType = dataType;
    }

    @Override
    public ConfigFile getConfigFile() {
        return ConfigService.get().getMessagesConfig();
    }

    @Override
    public String getHeader() {
        return "Replace with NONE to disable";
    }

    public void send(Player player, TagResolver resolver) {
        if (player == null) return;
        final UUID playerUUID = player.getUniqueId();
        if (dataType.equals(DataType.STRING_LIST)) {
            for (String message : getStringList()) {
                if (message.equals("NONE"))
                    continue;
                PlayerUtil.sendMessage(playerUUID, message, resolver);
            }
        } else if (dataType.equals(DataType.STRING)) {
            if (getString().equals("NONE"))
                return;
            PlayerUtil.sendMessage(playerUUID, getString(), resolver);
        }
    }

    public void send(Player player) {
        send(player, TagResolver.empty());
    }

    public void send(UUID playerUUID) {
        Player player = Bukkit.getPlayer(playerUUID);
        send(player, TagResolver.empty());
    }

    public void send(UUID playerUUID, TagResolver resolver) {
        Player player = Bukkit.getPlayer(playerUUID);
        send(player, resolver);
    }

    public void update() {
        DUEL_REQUEST_RECEIVER.set(
                DUEL_REQUEST_RECEIVER.getStringList().stream().map(
                        str -> str.replace("<hover:show_text:'&aClick to accept duel request'><click:run_command:'/duel accept-uuid <uuid>'>&a&l(ACCEPT)</click></hover>", "<accept><hover:show_text:'&aClick to accept duel request'>&a&l(ACCEPT)</hover></accept>")
                                .replace("<hover:show_text:'&cClick to deny duel request'><click:run_command:'/duel deny-uuid <uuid>'>&a&l(DENY)</click></hover>", "<deny><hover:show_text:'&cClick to deny duel request'>&a&l(DENY)</hover></deny>")
                ).toList()
        );
        REMATCH_REQUEST_RECEIVER.set(
                REMATCH_REQUEST_RECEIVER.getStringList().stream().map(
                        str -> str.replace("<hover:show_text:'&aClick to accept rematch request'><click:run_command:'/duel accept-uuid <uuid>'>&a&l(ACCEPT)</click></hover>", "<accept><hover:show_text:'&aClick to accept rematch request'>&a&l(ACCEPT)</hover></accept>")
                                .replace("<hover:show_text:'&cClick to deny rematch request'><click:run_command:'/duel deny-uuid <uuid>'>&a&l(DENY)</click></hover>", "<deny><hover:show_text:'&cClick to deny rematch request'>&a&l(DENY)</hover></deny>")
                ).toList()
        );
        PARTY_ADVERTISE_MESSAGE.set(
                PARTY_ADVERTISE_MESSAGE.getStringList().stream().map(
                        str -> str.replace("<click:run_command:'/party joinad <leader>'><hover:show_text:'&aClick to join their party'>&a(JOIN)</hover></click>", "<join><hover:show_text:'&aClick to join their party'>&a(JOIN)</hover></join>")
                ).toList()
        );
        PARTY_INVITATION.set(
                PARTY_INVITATION.getStringList().stream().map(
                        str -> str.replace("<click:run_command:'/party accept <leader>'><hover:show_text:'Click to join party'><green>(ACCEPT)</hover></click>", "<accept><hover:show_text:'Click to join party'><green>(ACCEPT)</hover></accept>")
                ).toList()
        );
        getConfigFile().save();
    }
}