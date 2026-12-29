package dev.sts.nationui;

import dev.tacyeet.warringnations.client.WnClientCommand;
import dev.tacyeet.warringnations.diplomacy.RelationState;
import dev.tacyeet.warringnations.nation.NationPermission;
import dev.tacyeet.warringnations.network.WnClientState;
import dev.tacyeet.warringnations.network.WnClientState.MemberEntry;
import dev.tacyeet.warringnations.network.WnClientState.NationEntry;
import dev.tacyeet.warringnations.network.WnClientState.RoleEntry;
import dev.tacyeet.warringnations.network.WnClientState.WarEntry;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;

/** Короткие вопросы к данным Warring Nations на клиенте и отправка его команд. */
final class Nations {
    static final int SUN = 4096;

    private Nations() {}

    static WnClientState state() {
        return WnClientState.get();
    }

    private static long sentAt = Long.MIN_VALUE / 2;

    static void send(String command) {
        sent();
        WnClientCommand.send(command);
    }

    /** Опасные команды мод выполняет только после второй, с confirm. Игрок уже согласился в нашем окне. */
    static void sendConfirmed(String command, String target) {
        send(command + " " + target);
        send(command + " confirm");
    }

    private static String confirmIfAsked;

    /** Пустую роль мод удаляет сразу, занятую после confirm. Есть ли она у лидера, клиент не знает, поэтому ждем вопроса мода. */
    static void sendConfirmedIfAsked(String command, String target) {
        confirmIfAsked = command + " confirm";
        send(command + " " + target);
    }

    static void answerConfirm(String message) {
        if (confirmIfAsked == null || !awaitsReply() || !message.contains("/" + confirmIfAsked)) return;
        String command = confirmIfAsked;
        confirmIfAsked = null;
        send(command);
    }

    static void sent() {
        sentAt = Util.getMillis();
    }

    /** Сообщение чата похоже на ответ на нашу команду, а не на случайное событие сервера. */
    static boolean awaitsReply() {
        return Util.getMillis() - sentAt < 3000;
    }

    private static long votedAt = Long.MIN_VALUE / 2;

    static void vote(boolean yes) {
        votedAt = Util.getMillis();
        WnClientCommand.send("war vote " + (yes ? "yes" : "no")); // итог видно на карточке, ответ в окне не нужен
    }

    /** После решающего голоса мод сам пробует объявить войну и ругает обычного игрока за нехватку прав. */
    static boolean voteNoise(String message) {
        return Util.getMillis() - votedAt < 3000 && message.contains("lacks permission");
    }

    /** Для аргументов из одного слова: мод читает "_" как пробел. */
    static String word(String name) {
        return name.replace(' ', '_');
    }

    /** Роль мод хранит одним словом, поэтому пробел в ее названии превращается в "_". */
    static String title(String role) {
        return role.replace('_', ' ');
    }

    static NationEntry own() {
        return state().ownNationId().flatMap(state()::nationById).orElse(null);
    }

    static UUID ownId() {
        return state().ownNationId().orElse(null);
    }

    static UUID me() {
        return Minecraft.getInstance().player.getUUID();
    }

    /** Лидера и co-leader сверяем с сервером: в offline mode у лицензионного аккаунта на клиенте другой UUID. */
    static boolean leading() {
        return ServerData.isLeader(me());
    }

    static boolean can(NationPermission permission) {
        if (leading()) return true;
        NationEntry own = own();
        MemberEntry member = member(me());
        if (own == null || member == null) return false;
        RoleEntry role = own.roleById(member.roleId()).orElse(null);
        return role != null && (role.supreme() || role.has(permission));
    }

    static MemberEntry member(UUID player) {
        return state().members().stream().filter(member -> member.playerId().equals(player)).findFirst().orElse(null);
    }

    static boolean isTopLeader() {
        MemberEntry member = member(me());
        return member != null && member.leader();
    }

    static boolean isOnline(UUID player) {
        var connection = Minecraft.getInstance().getConnection();
        return connection != null && connection.getPlayerInfo(player) != null;
    }

    static List<NationEntry> others() {
        return state().knownNations().stream().filter(nation -> !nation.nationId().equals(ownId()))
            .sorted(Comparator.comparing((NationEntry nation) -> !hasRequest(nation.nationId()))
                .thenComparing(nation -> warWith(nation.nationId()) == null)
                .thenComparing(NationEntry::name)).toList();
    }

    static boolean hasRequest(UUID nation) {
        return state().pendingAllyIn().contains(nation) || state().napPendingIn().contains(nation) || offersPeace(warWith(nation));
    }

    static int requests() {
        return (int) others().stream().filter(nation -> hasRequest(nation.nationId())).count();
    }

    static boolean allied(UUID nation) {
        return state().relations().stream().anyMatch(relation -> relation.nationId().equals(nation) && relation.state() == RelationState.ALLY);
    }

    static List<WarEntry> ownWars() {
        return state().activeWars().stream().filter(war -> war.attacker().equals(ownId()) || war.defender().equals(ownId())).toList();
    }

    static WarEntry warWith(UUID nation) {
        return ownWars().stream().filter(war -> enemy(war).equals(nation)).findFirst().orElse(null);
    }

    static UUID enemy(WarEntry war) {
        return war.attacker().equals(ownId()) ? war.defender() : war.attacker();
    }

    static String enemyName(WarEntry war) {
        return war.attacker().equals(ownId()) ? war.defenderName() : war.attackerName();
    }

    static boolean fighting(WarEntry war) {
        return !war.phase().equals("DECLARED");
    }

    static boolean offersPeace(WarEntry war) {
        return war != null && ServerData.war(war.warId()).peaceFrom().equals(enemy(war).toString());
    }

    /** Почему нельзя объявить войну, или null. Окончательно решает сервер. */
    static String warBlocked(NationEntry target) {
        UUID id = target.nationId();
        NationEntry own = own();
        if (own == null) return "You are not in a nation.";
        if (!can(NationPermission.DECLARE_WAR)) return "Your role can't declare wars.";
        int peace = ServerData.rule("peaceMinutes");
        if (peace > 0) return "Peace time: " + Ui.duration(peace) + " of server time left. No wars until then.";
        if (warWith(id) != null) return "You are already at war with them.";
        if (allied(id)) return "They are your ally. End the alliance first.";
        if (state().napActive().contains(id)) return "You have a truce. End it first.";
        ServerData.Vote vote = ServerData.vote(me());
        if (vote != null && !(vote.passed() && vote.target().equals(id))) return "Your nation is voting on a war now. Wait for the result.";
        int pause = ServerData.pauseMinutes(id);
        if (pause > 0) return "You fought each other recently. Wait " + Ui.duration(pause) + ".";
        int ratio = ServerData.rule("sizeRatio");
        if (ratio > 0 && own.memberCount() > ratio * target.memberCount()) {
            return "They are too small: " + own.memberCount() + " of you, " + target.memberCount() + " of them. The limit is " + ratio + " to 1.";
        }
        if (own.claimCount() == 0) return "Claim some land first.";
        if (ownWars().size() >= ServerData.rule("maxWars")) return "You already have " + ownWars().size() + " wars.";
        if (ServerData.treasury() < ServerData.rule("warCost")) {
            return "A war costs " + Ui.money(ServerData.rule("warCost")) + ". The treasury has " + Ui.money(ServerData.treasury()) + ".";
        }
        return null;
    }
}
