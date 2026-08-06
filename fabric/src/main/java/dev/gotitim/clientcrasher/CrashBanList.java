package dev.gotitim.clientcrasher;

import com.google.common.io.Files;
import com.google.gson.*;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.players.NameAndId;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class CrashBanList {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final List<String> addresses = new ArrayList<>();
    private final List<NameAndId> players = new ArrayList<>();
    private final File file;

    private CrashBanList(File file) {
        this.file = file;
    }

    public static CrashBanList init(File file) throws IOException {
        CrashBanList list = new CrashBanList(file);
        if (!file.exists()) {
            return list;
        }

        BufferedReader reader = Files.newReader(file, StandardCharsets.UTF_8);
        JsonObject contents = GSON.fromJson(reader, JsonObject.class);
        if (contents == null) {
            return list;
        }
        JsonElement addresses = contents.get("addresses");
        if (addresses != null) {
            for (JsonElement address : addresses.getAsJsonArray()) {
                list.addresses.add(address.getAsString());
            }
        }
        JsonElement players = contents.get("players");
        if (players != null) {
            for (JsonElement playerObj : players.getAsJsonArray()) {
                list.players.add(NameAndId.fromJson(playerObj.getAsJsonObject()));
            }
        }
        return list;
    }

    public void save() throws IOException {
        JsonObject result = new JsonObject();
        JsonArray addresses = new JsonArray();
        for (String address : this.addresses) {
            addresses.add(address);
        }
        JsonArray players = new JsonArray();
        for (NameAndId player : this.players) {
            JsonObject obj = new JsonObject();
            player.appendTo(obj);
            players.add(obj);
        }
        result.add("addresses", addresses);
        result.add("players", players);

        file.getParentFile().mkdirs();
        try (BufferedWriter writer = Files.newWriter(this.file, StandardCharsets.UTF_8)) {
            GSON.toJson(result, GSON.newJsonWriter(writer));
        }
    }

    public boolean has(ServerGamePacketListenerImpl sender) {
        return addresses.contains(sender.getPlayer().getIpAddress()) ||
                players.contains(sender.getPlayer().nameAndId());
    }

    public boolean add(String address) {
        return addresses.add(address);
    }

    public boolean add(NameAndId player) {
        return players.add(player);
    }

    public boolean remove(String address) {
        return addresses.remove(address);
    }

    public boolean remove(NameAndId player) {
        return players.remove(player);
    }

    public String[] getPlayerBanList() {
        return players.stream().map(NameAndId::name).toArray(String[]::new);
    }

    public String[] getIpBanList() {
        return addresses.toArray(String[]::new);
    }
}
