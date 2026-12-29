package dev.sts.nationui;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.UUID;

/** То, чего клиент Warring Nations не знает. Присылает kubejs/server_scripts/nation_ui.js. */
public final class ServerData {
    private static volatile JsonObject data = new JsonObject();

    private ServerData() {}

    /** Вызывает kubejs/client_scripts/nation_ui.js. */
    public static void set(String json) {
        data = JsonParser.parseString(json).getAsJsonObject();
    }

    static void clear() {
        data = new JsonObject();
    }

    private static JsonObject object(JsonObject parent, String key) {
        JsonElement value = parent.get(key);
        return value != null && value.isJsonObject() ? value.getAsJsonObject() : new JsonObject();
    }

    private static int integer(JsonObject parent, String key) {
        JsonElement value = parent.get(key);
        return value == null || value.isJsonNull() ? 0 : (int) value.getAsDouble();
    }

    private static boolean bool(JsonObject parent, String key) {
        JsonElement value = parent.get(key);
        return value != null && !value.isJsonNull() && value.getAsBoolean();
    }

    private static String string(JsonObject parent, String key) {
        JsonElement value = parent.get(key);
        return value == null || value.isJsonNull() ? "" : value.getAsString();
    }

    static int rule(String name) {
        return integer(object(data, "rules"), name);
    }

    static int treasury() {
        return integer(data, "treasury");
    }

    static boolean shopsClosed() {
        return bool(data, "shopsClosed");
    }

    static int forceLoaded() {
        return integer(data, "forceLoaded");
    }

    /** Лидер или co-leader. */
    static boolean isLeader(UUID player) {
        JsonArray leaders = data.getAsJsonArray("leaders");
        if (leaders == null) return false;
        for (JsonElement leader : leaders) {
            if (leader.getAsString().equals(player.toString())) return true;
        }
        return false;
    }

    record Capital(String name, String dimension, int x, int z, boolean chosen) {
        String title() {
            return !name.isEmpty() ? name : chosen ? "Capital" : "Not chosen";
        }
    }

    /** null, если у нации нет земли. */
    static Capital capital() {
        JsonObject capital = object(data, "capital");
        if (!capital.has("x")) return null;
        return new Capital(string(capital, "name"), string(capital, "dimension"), integer(capital, "x"), integer(capital, "z"), bool(capital, "chosen"));
    }

    record Presence(int members, int online, boolean raidable) {}

    static Presence presence(UUID nation) {
        JsonObject entry = object(object(data, "nations"), nation.toString());
        return new Presence(integer(entry, "members"), integer(entry, "online"), bool(entry, "raidable"));
    }

    /** Голосование своей нации за войну. mine: null, если игрок еще не голосовал. passed: осталось объявить войну. */
    record Vote(UUID target, int yes, int no, int members, int needed, int left, boolean passed, Boolean mine) {}

    /** null, если голосования нет. */
    static Vote vote(UUID player) {
        JsonObject vote = object(data, "vote");
        if (!vote.has("target")) return null;
        JsonObject votes = object(vote, "votes");
        String id = player.toString();
        return new Vote(UUID.fromString(string(vote, "target")), integer(vote, "yes"), integer(vote, "no"), integer(vote, "members"),
            integer(vote, "needed"), integer(vote, "left"), bool(vote, "passed"), votes.has(id) ? bool(votes, id) : null);
    }

    /** Сколько минут еще нельзя объявить войну этой нации. */
    static int pauseMinutes(UUID nation) {
        return integer(object(data, "pauses"), nation.toString());
    }

    /** Сколько минут осталось от отмененного перемирия. */
    static int noticeMinutes(UUID nation) {
        return integer(object(data, "notices"), nation.toString());
    }

    record Side(int held, boolean contested) {}

    private static Side side(JsonObject war, String key) {
        JsonObject side = object(war, key);
        return new Side(integer(side, "held"), bool(side, "contested"));
    }

    /** known = false, пока сервер не прислал эту войну. */
    record War(boolean known, int left, Side own, Side enemy, String peaceFrom) {}

    static War war(UUID warId) {
        JsonObject wars = object(data, "wars");
        JsonObject war = object(wars, warId.toString());
        return new War(wars.has(warId.toString()), integer(war, "left"), side(war, "own"), side(war, "enemy"), string(war, "peaceFrom"));
    }
}
