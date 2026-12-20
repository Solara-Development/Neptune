package dev.lrxh.neptune.profile.impl;

import dev.lrxh.api.events.PlayerLeaveEvent;
import dev.lrxh.api.profile.IProfile;
import dev.lrxh.api.profile.IProfileState;
import dev.lrxh.api.match.IMatch;
import dev.lrxh.neptune.API;
import dev.lrxh.neptune.Neptune;
import dev.lrxh.neptune.configs.impl.MessagesLocale;
import dev.lrxh.neptune.configs.impl.SettingsLocale;
import dev.lrxh.neptune.feature.cosmetics.KillEffect;
import dev.lrxh.neptune.feature.cosmetics.impl.cosmetics.armortrims.ArmorTrimCosmetic;
import dev.lrxh.neptune.feature.cosmetics.impl.cosmetics.killmessage.KillMessageCosmetic;
import dev.lrxh.neptune.feature.cosmetics.impl.cosmetics.shieldpatterns.ShieldPatternCosmetic;
import dev.lrxh.neptune.feature.customkit.CustomKitService;
import dev.lrxh.neptune.feature.divisions.DivisionService;
import dev.lrxh.neptune.feature.hotbar.HotbarService;
import dev.lrxh.neptune.feature.party.Party;
import dev.lrxh.neptune.feature.party.PartyService;
import dev.lrxh.neptune.game.arena.procedure.ArenaProcedure;
import dev.lrxh.neptune.game.duel.DuelRequest;
import dev.lrxh.neptune.game.kit.Kit;
import dev.lrxh.neptune.game.kit.KitService;
import dev.lrxh.neptune.game.kit.procedure.KitProcedure;
import dev.lrxh.neptune.game.match.Match;
import dev.lrxh.neptune.profile.data.*;
import dev.lrxh.neptune.providers.database.DatabaseService;
import dev.lrxh.neptune.providers.request.Request;
import dev.lrxh.neptune.providers.database.impl.DataDocument;
import dev.lrxh.neptune.utils.Cooldown;
import dev.lrxh.neptune.utils.ItemUtils;
import dev.lrxh.neptune.utils.PlayerUtil;
import dev.lrxh.neptune.utils.tasks.NeptuneRunnable;
import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionAttachmentInfo;

import java.util.*;
import java.util.concurrent.CompletableFuture;

@Getter
@Setter
public class Profile implements IProfile {
    private final UUID playerUUID;
    private Map<String, Cooldown> cooldowns;
    private String username;
    private ProfileState state;
    private String customState;
    private Neptune plugin;
    private GameData gameData;
    private SettingData settingData;
    private Visibility visibility;
    private ArenaProcedure arenaProcedure;
    private KitProcedure kitProcedure;
    private Player partyInviteTarget;
    private boolean fake;

    public Profile(String name, UUID uuid, Neptune plugin, boolean fake) {
        this.plugin = plugin;
        this.username = name;
        this.playerUUID = uuid;
        this.state = ProfileState.IN_LOBBY;
        this.gameData = new GameData(this);
        this.settingData = new SettingData(plugin);
        this.visibility = new Visibility(playerUUID);
        this.arenaProcedure = new ArenaProcedure();
        this.kitProcedure = new KitProcedure();
        this.fake = fake;
        this.cooldowns = new HashMap<>();
    }

    public static CompletableFuture<Profile> create(String name, UUID uuid, Neptune plugin, boolean fake) {
        Profile profile = new Profile(name, uuid, plugin, fake);
        return load(profile);
    }

    public static CompletableFuture<Profile> load(Profile profile) {
        return DatabaseService.get().getDatabase().getUserData(profile.getPlayerUUID())
                .thenApply(dataDocument -> {
                    if (dataDocument == null) {
                        save(profile);
                        return profile;
                    }

                    GameData gameData = profile.getGameData();
                    SettingData settingData = profile.getSettingData();

                    gameData.setMatchHistories(
                            gameData.deserializeHistory(dataDocument.getList("history", new ArrayList<>())));

                    CustomKitService.get().load(profile.getPlayerUUID(),
                            dataDocument.getList("customKits", new ArrayList<>()));

                    DataDocument kitStatistics = dataDocument.getDataDocument("kitData");
                    DataDocument settings = dataDocument.getDataDocument("settings");
                    for (Kit kit : KitService.get().kits) {
                        DataDocument kitDocument = kitStatistics.getDataDocument(kit.getName());
                        if (kitDocument == null)
                            continue;

                        KitData profileKitData = gameData.get(kit);
                        profileKitData.setCurrentStreak(kitDocument.getInteger("WIN_STREAK_CURRENT", 0));
                        profileKitData.setKills(kitDocument.getInteger("KILLS", 0));
                        profileKitData.setDeaths(kitDocument.getInteger("DEATHS", 0));
                        profileKitData.setWins(kitDocument.getInteger("WINS", 0));
                        profileKitData.setLosses(kitDocument.getInteger("LOSSES", 0));
                        profileKitData.setElo(kitDocument.getInteger("ELO", SettingsLocale.STARTING_ELO.getInt()));
                        profileKitData.setDivision(DivisionService.get().getDivisionByElo(profileKitData.getElo()));
                        profileKitData.setBestStreak(kitDocument.getInteger("WIN_STREAK_BEST", 0));
                        profileKitData.setKitLoadout(
                                Objects.equals(kitDocument.getString("kit"), "")
                                        ? kit.getItems()
                                        : ItemUtils.deserialize(kitDocument.getString("kit")));
                        profileKitData.setCustomTrim(readCustomTrim(kitDocument));

                        DataDocument customPersistentData = kitDocument.getDataDocument("customPersistentData");
                        if (customPersistentData != null) {
                            for (String key : customPersistentData.data.keySet()) {
                                profileKitData.setPersistentData(key, customPersistentData.data.get(key));
                            }
                        }

                        profileKitData.updateDivision();
                    }

                    gameData.setLastPlayedKit(kitStatistics.getString("lastPlayedKit", ""));
                    settingData.setPlayerVisibility(settings.getBoolean("showPlayers", true));
                    settingData.setAllowSpectators(settings.getBoolean("allowSpectators", true));
                    settingData.setAllowDuels(settings.getBoolean("allowDuels", true));
                    settingData.setAllowParty(settings.getBoolean("allowParty", true));
                    settingData.setMaxPing(settings.getInteger("maxPing", 350));
                    settingData.setKillEffect(KillEffect.valueOf(settings.getString("killEffect", "NONE")));
                    settingData.setMenuSound(settings.getBoolean("menuSound", false));
                    settingData.setKillMessagePackage(KillMessageCosmetic.get().getOrDefault(settings.getString("deathMessagePackage")));
                    settingData.setArmorTrimPackage(ArmorTrimCosmetic.get().getOrDefault(settings.getString("armorTrimPackage")));
                    settingData.setCustomTrim(readCustomTrim(settings));
                    settingData.setShieldPatternPackage(ShieldPatternCosmetic.get().getOrDefault(settings.getString("shieldPatternPackage")));

                    DataDocument globalCustomPersistentData = dataDocument.getDataDocument("customPersistentData");
                    if (globalCustomPersistentData != null) {
                        for (String key : globalCustomPersistentData.data.keySet()) {
                            gameData.setPersistentData(key, globalCustomPersistentData.data.get(key));
                        }
                    }

                    gameData.getGlobalStats().update();

                    return profile;
                });
    }

    public static CompletableFuture<Void> save(Profile profile) {
        return CompletableFuture.runAsync(() -> {
            GameData gameData = profile.getGameData();
            SettingData settingData = profile.getSettingData();

            DataDocument dataDocument = new DataDocument();
            dataDocument.put("uuid", profile.getPlayerUUID().toString());
            dataDocument.put("username", profile.getUsername());

            dataDocument.put("history", gameData.serializeHistory());

            dataDocument.put("customKits", CustomKitService.get().serialize(profile.getPlayerUUID()));

            DataDocument kitStatsDoc = new DataDocument();

            for (Kit kit : KitService.get().kits) {
                DataDocument kitStatisticsDocument = new DataDocument();
                KitData entry = gameData.get(kit);

                kitStatisticsDocument.put("WIN_STREAK_CURRENT", entry.getCurrentStreak());
                kitStatisticsDocument.put("WINS", entry.getWins());
                kitStatisticsDocument.put("LOSSES", entry.getLosses());
                kitStatisticsDocument.put("KILLS", entry.getKills());
                kitStatisticsDocument.put("DEATHS", entry.getDeaths());
                kitStatisticsDocument.put("ELO", entry.getElo());
                kitStatisticsDocument.put("WIN_STREAK_BEST", entry.getBestStreak());
                kitStatisticsDocument.put(
                        "kit",
                        (entry.getKitLoadout() == null || entry.getKitLoadout().isEmpty())
                                ? ""
                                : ItemUtils.serialize(entry.getKitLoadout()));

                entry.updateDivision();

                DataDocument customPersistentData = new DataDocument();
                for (String key : entry.getPersistentData().keySet()) {
                    customPersistentData.put(key, entry.getPersistentData().get(key));
                }
                kitStatisticsDocument.put("customPersistentData", customPersistentData);
                writeCustomTrim(kitStatisticsDocument, entry.getCustomTrim());

                kitStatsDoc.put(kit.getName(), kitStatisticsDocument);
            }

            kitStatsDoc.put("lastPlayedKit", gameData.getLastPlayedKit());
            dataDocument.put("kitData", kitStatsDoc);

            DataDocument settingsDoc = new DataDocument();
            settingsDoc.put("showPlayers", settingData.isPlayerVisibility());
            settingsDoc.put("allowSpectators", settingData.isAllowSpectators());
            settingsDoc.put("allowDuels", settingData.isAllowDuels());
            settingsDoc.put("allowParty", settingData.isAllowParty());
            settingsDoc.put("maxPing", settingData.getMaxPing());
            settingsDoc.put("killEffect", settingData.getKillEffect().toString());
            settingsDoc.put("menuSound", settingData.isMenuSound());
            settingsDoc.put("deathMessagePackage", settingData.getKillMessagePackage().getName());
            settingsDoc.put("armorTrimPackage", settingData.getArmorTrimPackage().getName());
            writeCustomTrim(settingsDoc, settingData.getCustomTrim());
            settingsDoc.put("shieldPatternPackage", settingData.getShieldPatternPackage().getName());
            dataDocument.put("settings", settingsDoc);

            DataDocument globalCustomPersistentData = new DataDocument();
            for (String key : gameData.getPersistentData().keySet()) {
                globalCustomPersistentData.put(key, gameData.getPersistentData().get(key));
            }
            dataDocument.put("customPersistentData", globalCustomPersistentData);

            DatabaseService.get().getDatabase().replace(profile.getPlayerUUID(), dataDocument);
        });
    }

    private static CustomTrim readCustomTrim(DataDocument document) {
        Object value = document.data.get("customTrim");
        if (!(value instanceof DataDocument trimDocument)) return null;
        Object none = trimDocument.data.get("none");
        Object pattern = trimDocument.data.get("pattern");
        Object material = trimDocument.data.get("material");
        if (!(none instanceof Boolean) && !(pattern instanceof String) && !(material instanceof String)) return null;
        return CustomTrim.fromStorage(pattern instanceof String ? (String) pattern : null,
                material instanceof String ? (String) material : null, Boolean.TRUE.equals(none));
    }

    private static void writeCustomTrim(DataDocument document, CustomTrim trim) {
        if (trim == null) return;
        DataDocument trimDocument = new DataDocument();
        trimDocument.put("none", trim.isNone());
        if (!trim.isNone()) {
            trimDocument.put("pattern", trim.getPatternKey());
            trimDocument.put("material", trim.getMaterialKey());
        }
        document.put("customTrim", trimDocument);
    }

    public void handleVisibility() {
        visibility.handle();
    }

    public void setState(ProfileState profileState) {
        state = profileState;
        customState = "";
        handleVisibility();
        HotbarService.get().giveItems(getPlayer());
    }

    @Override
    public void setState(String customState) {
        this.customState = "";
        switch (customState) {
            case "neptune:in_lobby" -> this.state = ProfileState.IN_LOBBY;
            case "neptune:in_game" -> this.state = ProfileState.IN_GAME;
            case "neptune:in_kiteditor" -> this.state = ProfileState.IN_KIT_EDITOR;
            case "neptune:in_party" -> this.state = ProfileState.IN_PARTY;
            case "neptune:spectating" -> this.state = ProfileState.IN_SPECTATOR;
            case "neptune:in_queue" -> this.state = ProfileState.IN_QUEUE;
            default -> {
                this.state = ProfileState.IN_CUSTOM;
                this.customState = customState;
            }
        }
        handleVisibility();
    }

    @Override
    public void toLobby() {
        setState(ProfileState.IN_LOBBY);
        PlayerUtil.teleportToSpawn(playerUUID);
        if (getMatch() != null) {
            getMatch().onDeath(getMatch().getParticipant(playerUUID));
        }
        getPlayer().setHealth(20);
    }

    public boolean hasState(IProfileState state) {
        return this.state.equals(state);
    }

    @Override
    public boolean hasState(String customState) {
        if (this.state != ProfileState.IN_CUSTOM) {
            return switch (customState) {
                case "neptune:in_lobby" -> this.state == ProfileState.IN_LOBBY;
                case "neptune:in_game" -> this.state == ProfileState.IN_GAME;
                case "neptune:in_kiteditor" -> this.state == ProfileState.IN_KIT_EDITOR;
                case "neptune:in_party" -> this.state == ProfileState.IN_PARTY;
                case "neptune:spectating" -> this.state == ProfileState.IN_SPECTATOR;
                case "neptune:in_queue" -> this.state == ProfileState.IN_QUEUE;
                default -> false;
            };
        }
        return this.customState.equals(customState);
    }

    @Override
    public String getProfileState() {
        if (state != ProfileState.IN_CUSTOM) {
            return switch (state) {
                case IN_LOBBY -> "neptune:in_lobby";
                case IN_GAME -> "neptune:in_game";
                case IN_KIT_EDITOR -> "neptune:in_kiteditor";
                case IN_PARTY -> "neptune:in_party";
                case IN_SPECTATOR -> "neptune:spectating";
                case IN_QUEUE -> "neptune:in_queue";
                default -> "neptune:unknown";
            };
        }
        return customState != null && !customState.isEmpty() ? customState : "neptune:unknown";
    }


    public boolean hasState(ProfileState... profileStates) {
        for (ProfileState profileState : profileStates) {
            if (profileState.equals(state)) {
                return true;
            }
        }
        return false;
    }

    public void addCooldown(String name, int millis) {
        Cooldown cooldown = new Cooldown(millis);
        cooldowns.put(name, cooldown);
        cooldown.start();
    }

    public void addCooldown(String name, int millis, NeptuneRunnable runnable) {
        Cooldown cooldown = new Cooldown(millis, runnable);
        cooldowns.put(name, cooldown);
        cooldown.start();
    }

    public boolean hasCooldownEnded(String name) {
        if (!cooldowns.containsKey(name)) {
            return true;
        }

        if (cooldowns.get(name).isExpired()) {
            cooldowns.remove(name);
            return true;
        }

        return false;
    }

    public Player getPlayer() {
        return Bukkit.getPlayer(playerUUID);
    }

    public void forfeit() {
        ProfileState state = getState();
        String previousStatus = getProfileState();
        switch (state) {
            case IN_SPECTATOR:
                getMatch().removeSpectator(getPlayer().getUniqueId(), true);
                return;
            case IN_GAME:
                getMatch().onLeave(getMatch().getParticipant(getPlayer().getUniqueId()), false);
                MessagesLocale.MATCH_FORFEIT.send(getPlayer());
                return;
            case IN_CUSTOM:
                PlayerUtil.reset(getPlayer());
                setState(ProfileState.IN_LOBBY);
                PlayerUtil.teleportToSpawn(getPlayer().getUniqueId());
                return;
            default:
                break;
        }
        PlayerLeaveEvent event = new PlayerLeaveEvent(this, previousStatus);
        Bukkit.getPluginManager().callEvent(event);
        PlayerUtil.teleportToSpawn(getPlayer().getUniqueId());
    }

    public void sendRequest(DuelRequest duelRequest, boolean rematch) {
        UUID senderUUID = duelRequest.getSender();

        Player sender = Bukkit.getPlayer(senderUUID);
        if (sender == null) {
            if (duelRequest.getArena() != null) duelRequest.getArena().remove();
            return;
        }

        Player player = Bukkit.getPlayer(playerUUID);
        if (player == null) {
            if (duelRequest.getArena() != null) duelRequest.getArena().remove();
            return;
        }

        duelRequest.sendSenderMessage(playerUUID, rematch);

        // sending again replaces the old request, so give its arena back
        if (gameData.getRequests().get(senderUUID) instanceof DuelRequest previous
                && previous.getArena() != null) {
            previous.getArena().remove();
        }

        gameData.addRequest(duelRequest, senderUUID, ignore -> {
            (rematch ? MessagesLocale.REMATCH_EXPIRED : MessagesLocale.DUEL_EXPIRED)
                    .send(senderUUID, Placeholder.unparsed("player", player.getName()));
            if (duelRequest.getArena() != null) duelRequest.getArena().remove();
        });

        duelRequest.sendReceiverMessage(playerUUID, rematch);
    }

    public Party createParty() {
        if (gameData.getParty() != null) {
            MessagesLocale.PARTY_ALREADY_IN.send(playerUUID);
            return null;
        }
        Party party = new Party(playerUUID, getPartyLimit(), plugin);
        PartyService.get().addParty(party);
        API.getProfile(playerUUID).getGameData().setParty(party);
        MessagesLocale.PARTY_CREATE.send(playerUUID);
        return party;
    }

    public void disband() {
        Party party = gameData.getParty();

        if (party == null) {
            return;
        }

        party.broadcast(MessagesLocale.PARTY_LEFT, Placeholder.unparsed("player", username));
        party.remove(playerUUID);
    }

    public void acceptDuel(UUID senderUUID) {
        Request request = gameData.getRequests().get(senderUUID);
        if (!(request instanceof DuelRequest duelRequest)) return;
        duelRequest.start(playerUUID);
        gameData.removeRequest(senderUUID);
    }

    public int getPartyLimit() {
        int max = 10;
        for (PermissionAttachmentInfo perm : getPlayer().getEffectivePermissions()) {
            String permission = perm.getPermission();
            if (permission.startsWith("neptune.party.max.")) {
                try {
                    int value = Integer.parseInt(permission.substring("neptune.party.max.".length()));
                    if (value > max) {
                        max = value;
                    }
                } catch (NumberFormatException ignore) {
                }
            }
        }
        return max;
    }

    public Match getMatch() {
        return gameData.getMatch();
    }

    @Override
    public IMatch getIMatch() {
        return gameData.getMatch();
    }

    public void setMatch(Match match) {
        gameData.setMatch(match);
    }

}
