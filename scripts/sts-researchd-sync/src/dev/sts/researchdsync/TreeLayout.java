package dev.sts.researchdsync;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 * Places the research tree so that no line runs through a research it does
 * not belong to. Knows nothing about Minecraft: researches are the numbers
 * 0..n-1, and the same input always gives the same picture.
 *
 * Rows come from the longest chain of requirements. A line that skips rows
 * gets a slot of its own in each row it passes. Then: order the slots inside
 * the rows (many tries, best one wins), pull connected slots under each other,
 * and give every horizontal piece its own height between two rows.
 */
public final class TreeLayout {
    private static final int W = 20, H = 24;      // size of a research box
    private static final int BOX_GAP = 10;        // between two boxes
    private static final int LINE_GAP = 6;        // between a box and a line that passes it
    private static final int LINES_GAP = 5;       // between two passing lines
    private static final int ENTRY = 4;           // between two lines entering one box
    private static final int MARGIN = 6;          // between a box and the nearest horizontal piece
    private static final int TRACK = 4;           // between two horizontal pieces
    private static final int MIN_ROW_GAP = 16;
    private static final int TRIES = 60;

    /** A straight piece of a line, both ends included. */
    public record Piece(int x1, int y1, int x2, int y2) {}

    /** Top left corner of every box, and the lines. */
    public record Result(int[] x, int[] y, List<Piece> pieces) {}

    /** A box, or the place where a line passes a row. */
    private static final class Slot {
        final int box; // -1 for a passing line
        final int row;
        final List<Slot> up = new ArrayList<>(), down = new ArrayList<>();
        int pos;
        double x, anchor;
        int cx;

        Slot(int box, int row) {
            this.box = box;
            this.row = row;
        }
    }

    /** Everything one slot sends to the next row: one shared line that branches. */
    private static final class Net {
        int from;
        int[] to;
        int lo, hi, track = -1;
    }

    private final int n;
    private final int bigBox, bigX, bigY;
    private final List<List<Slot>> rows = new ArrayList<>();
    private final List<List<Slot>> passing = new ArrayList<>(); // the slots of each line that skips rows

    /**
     * @param edges {parent, child} pairs
     * @param big   the box that is drawn bigger, or -1
     * @param growX how much it sticks out on the left and right
     * @param growY how much it sticks out above and below
     */
    public static Result compute(int n, List<int[]> edges, int big, int growX, int growY) {
        return new TreeLayout(n, edges, big, growX, growY).run();
    }

    private TreeLayout(int n, List<int[]> edges, int big, int growX, int growY) {
        this.n = n;
        this.bigBox = big;
        this.bigX = growX;
        this.bigY = growY;

        boolean[][] direct = new boolean[n][n], reach = new boolean[n][n];
        for (int[] e : edges) if (e[0] != e[1]) direct[e[0]][e[1]] = true;
        for (int i = 0; i < n; i++) reach[i] = direct[i].clone();
        for (int k = 0; k < n; k++)
            for (int i = 0; i < n; i++)
                if (reach[i][k]) for (int j = 0; j < n; j++) reach[i][j] |= reach[k][j];

        // A requirement that already follows from another one gets no line. Loops can't be drawn at all.
        for (int a = 0; a < n; a++)
            for (int b = 0; b < n; b++) {
                if (!direct[a][b]) continue;
                boolean skip = reach[b][a];
                for (int k = 0; k < n && !skip; k++) skip = k != b && direct[a][k] && reach[k][b];
                if (skip) direct[a][b] = false;
            }

        int[] row = new int[n];
        for (int round = 0; round < n; round++)
            for (int a = 0; a < n; a++)
                for (int b = 0; b < n; b++) if (direct[a][b]) row[b] = Math.max(row[b], row[a] + 1);
        int count = Arrays.stream(row).max().orElse(0) + 1;
        for (int r = 0; r < count; r++) rows.add(new ArrayList<>());

        Slot[] boxes = new Slot[n];
        for (int i = 0; i < n; i++) rows.get(row[i]).add(boxes[i] = new Slot(i, row[i]));
        for (int a = 0; a < n; a++) {
            int last = row[a];
            for (int b = 0; b < n; b++) if (direct[a][b]) last = Math.max(last, row[b]);
            Slot at = boxes[a];
            List<Slot> line = new ArrayList<>();
            for (int r = row[a] + 1; r <= last; r++) {
                for (int b = 0; b < n; b++) if (direct[a][b] && row[b] == r) link(at, boxes[b]);
                if (r < last) {
                    Slot pass = new Slot(-1, r);
                    rows.get(r).add(pass);
                    line.add(pass);
                    link(at, pass);
                    at = pass;
                }
            }
            if (!line.isEmpty()) passing.add(line);
        }
    }

    private static void link(Slot a, Slot b) {
        a.down.add(b);
        b.up.add(a);
    }

    private Result run() {
        if (n == 0) return new Result(new int[0], new int[0], List.of());
        Random random = new Random(7);
        List<List<Slot>> best = null;
        double bestCost = Double.MAX_VALUE;
        for (int t = 0; t < TRIES; t++) {
            if (t > 0) for (List<Slot> row : rows) java.util.Collections.shuffle(row, random);
            order();
            place();
            double cost = 40.0 * crossings() + length();
            if (cost < bestCost) {
                bestCost = cost;
                best = new ArrayList<>();
                for (List<Slot> row : rows) best.add(new ArrayList<>(row));
            }
        }
        for (int r = 0; r < rows.size(); r++) {
            rows.set(r, best.get(r));
            number(rows.get(r));
        }
        place();
        return route();
    }

    // ---- order inside the rows ----

    private static void number(List<Slot> row) {
        for (int i = 0; i < row.size(); i++) row.get(i).pos = i;
    }

    private void order() {
        rows.forEach(TreeLayout::number);
        for (int sweep = 0; sweep < 8; sweep++) {
            boolean down = sweep % 2 == 0;
            for (int i = 0; i < rows.size(); i++) {
                List<Slot> row = rows.get(down ? i : rows.size() - 1 - i);
                for (Slot s : row) {
                    List<Slot> near = down ? s.up : s.down;
                    s.x = near.stream().mapToInt(o -> o.pos).average().orElse(s.pos);
                }
                row.sort(Comparator.comparingDouble(s -> s.x));
                number(row);
            }
        }
        boolean better = true;
        for (int round = 0; round < 20 && better; round++) {
            better = false;
            for (List<Slot> row : rows)
                for (int i = 0; i + 1 < row.size(); i++) {
                    Slot a = row.get(i), b = row.get(i + 1);
                    if (pair(b.up, a.up) + pair(b.down, a.down) < pair(a.up, b.up) + pair(a.down, b.down)) {
                        row.set(i, b);
                        row.set(i + 1, a);
                        number(row);
                        better = true;
                    }
                }
        }
    }

    /** Crossings between the lines of two neighbours when the first one stands on the left. */
    private static int pair(List<Slot> left, List<Slot> right) {
        int c = 0;
        for (Slot a : left) for (Slot b : right) if (a.pos > b.pos) c++;
        return c;
    }

    private int crossings() {
        int c = 0;
        for (List<Slot> row : rows)
            for (int i = 0; i < row.size(); i++)
                for (int j = i + 1; j < row.size(); j++) c += pair(row.get(i).down, row.get(j).down);
        return c;
    }

    private double length() {
        double sum = 0;
        for (List<Slot> row : rows) for (Slot s : row) for (Slot d : s.down) sum += Math.abs(s.x - d.x);
        return sum;
    }

    // ---- x positions ----

    private double half(Slot s) {
        return s.box < 0 ? 0 : W / 2.0 + (s.box == bigBox ? bigX : 0);
    }

    private double gap(Slot a, Slot b) {
        int free = a.box >= 0 && b.box >= 0 ? BOX_GAP : a.box < 0 && b.box < 0 ? LINES_GAP : LINE_GAP;
        return half(a) + half(b) + free;
    }

    private void place() {
        for (List<Slot> row : rows) {
            double x = 0;
            for (int i = 0; i < row.size(); i++) {
                if (i > 0) x += gap(row.get(i - 1), row.get(i));
                row.get(i).x = x;
            }
            for (Slot s : row) s.x -= x / 2;
        }
        for (int round = 0; round < 60; round++) {
            // First let everything find its place, then hold each passing line at one x so it stays straight
            boolean hold = round >= 30;
            if (hold)
                for (List<Slot> line : passing) {
                    double mean = line.stream().mapToDouble(s -> s.x).average().getAsDouble();
                    for (Slot s : line) s.anchor = mean;
                }
            for (int i = 0; i < rows.size(); i++) settle(rows.get(round % 2 == 0 ? i : rows.size() - 1 - i), hold);
        }
        for (List<Slot> row : rows) {
            int last = Integer.MIN_VALUE;
            for (int i = 0; i < row.size(); i++) {
                Slot s = row.get(i);
                s.cx = (int) Math.round(s.x);
                if (i > 0) s.cx = Math.max(s.cx, last + (int) Math.ceil(gap(row.get(i - 1), s)));
                last = s.cx;
            }
        }
        for (List<Slot> line : passing) straighten(line);
        for (List<Slot> row : rows)
            for (Slot s : row) {
                if (s.up.size() != 1) continue;
                Slot from = s.up.get(0);
                if (s.box >= 0) nudge(List.of(s), from.cx);
                else if (from.box >= 0)
                    for (List<Slot> line : passing) if (line.get(0) == s) nudge(line, from.cx);
            }
    }

    /** Moves slots that almost stand under their parent exactly under it, if there is room in every row. */
    private void nudge(List<Slot> slots, int to) {
        int x = slots.get(0).cx;
        if (x == to || Math.abs(x - to) > 5 || slots.stream().anyMatch(s -> s.cx != x)) return;
        for (Slot s : slots) {
            List<Slot> row = rows.get(s.row);
            if (s.pos > 0 && to - row.get(s.pos - 1).cx < gap(row.get(s.pos - 1), s)) return;
            if (s.pos + 1 < row.size() && row.get(s.pos + 1).cx - to < gap(s, row.get(s.pos + 1))) return;
        }
        for (Slot s : slots) s.cx = to;
    }

    /** Removes the last small bends that rounding and tight rows leave in a passing line. */
    private void straighten(List<Slot> line) {
        for (int from = 0; from < line.size(); ) {
            int lo = Integer.MIN_VALUE / 2, hi = Integer.MAX_VALUE / 2, sum = 0, to = from;
            for (; to < line.size(); to++) {
                Slot s = line.get(to);
                List<Slot> row = rows.get(s.row);
                int l = lo, h = hi;
                if (s.pos > 0) l = Math.max(l, row.get(s.pos - 1).cx + (int) Math.ceil(gap(row.get(s.pos - 1), s)));
                if (s.pos + 1 < row.size()) h = Math.min(h, row.get(s.pos + 1).cx - (int) Math.ceil(gap(s, row.get(s.pos + 1))));
                if (l > h) break;
                lo = l;
                hi = h;
                sum += s.cx;
            }
            if (to == from) { // no room at all, leave it
                from++;
                continue;
            }
            int x = Math.clamp(Math.round(sum / (float) (to - from)), lo, hi);
            for (; from < to; from++) line.get(from).cx = x;
        }
    }

    /** Moves a row as close as possible to where its connections want it, keeping order and gaps. */
    private void settle(List<Slot> row, boolean hold) {
        int m = row.size();
        double[] shift = new double[m], mean = new double[m], weight = new double[m];
        int[] size = new int[m];
        int blocks = 0;
        for (int i = 0; i < m; i++) {
            Slot s = row.get(i);
            if (i > 0) shift[i] = shift[i - 1] + gap(row.get(i - 1), s);
            double sum = 0.05 * s.x, w = 0.05;
            for (List<Slot> side : List.of(s.up, s.down))
                for (Slot o : side) {
                    // A passing line looks best without bends, so it pulls harder
                    double pull = (s.box < 0 && o.box < 0 ? 8 : s.box < 0 || o.box < 0 ? 3 : 1) / (double) side.size();
                    sum += pull * o.x;
                    w += pull;
                }
            if (hold && s.box < 0) {
                sum += 200 * s.anchor;
                w += 200;
            }
            mean[blocks] = sum / w - shift[i];
            weight[blocks] = w;
            size[blocks++] = 1;
            while (blocks > 1 && mean[blocks - 2] > mean[blocks - 1]) {
                double both = weight[blocks - 2] + weight[blocks - 1];
                mean[blocks - 2] = (mean[blocks - 2] * weight[blocks - 2] + mean[blocks - 1] * weight[blocks - 1]) / both;
                weight[blocks - 2] = both;
                size[blocks - 2] += size[--blocks];
            }
        }
        for (int b = 0, i = 0; b < blocks; b++) for (int k = 0; k < size[b]; k++, i++) row.get(i).x = mean[b] + shift[i];
    }

    // ---- lines ----

    private Result route() {
        int[] x = new int[n], y = new int[n];
        List<Piece> pieces = new ArrayList<>();
        int top = 0;
        for (int r = 0; r < rows.size(); r++) {
            List<Slot> row = rows.get(r);
            for (Slot s : row)
                if (s.box >= 0) {
                    x[s.box] = s.cx - W / 2;
                    y[s.box] = top;
                }
            if (r + 1 == rows.size()) break;

            List<Net> nets = nets(row);
            int tracks = tracks(nets);
            int above = MARGIN + (row.stream().anyMatch(s -> s.box >= 0 && s.box == bigBox) ? bigY : 0);
            int below = MARGIN + (rows.get(r + 1).stream().anyMatch(s -> s.box >= 0 && s.box == bigBox) ? bigY : 0);
            int spare = Math.max(0, MIN_ROW_GAP - 2 * MARGIN - (tracks - 1) * TRACK);
            int start = top + H, end = start + above + below + Math.max(0, tracks - 1) * TRACK + spare;
            int passed = end + H; // lines that go on are drawn through the next row too
            List<Slot> next = rows.get(r + 1);
            for (Net net : nets) {
                int level = start + above + spare / 2 + Math.max(0, net.track) * TRACK;
                pieces.add(new Piece(net.from, start, net.from, level));
                if (net.lo < net.hi) pieces.add(new Piece(net.lo, level, net.hi, level));
                for (int t : net.to) {
                    boolean on = next.stream().anyMatch(s -> s.box < 0 && s.cx == t);
                    pieces.add(new Piece(t, level, t, on ? passed : end));
                }
            }
            top = end;
        }
        return new Result(x, y, pieces);
    }

    private static List<Net> nets(List<Slot> row) {
        List<Net> nets = new ArrayList<>();
        for (Slot s : row) {
            if (s.down.isEmpty()) continue;
            Net net = new Net();
            net.from = s.cx;
            net.to = s.down.stream().mapToInt(d -> {
                List<Slot> in = new ArrayList<>(d.up);
                in.sort(Comparator.comparingInt(o -> o.cx));
                int step = Math.min(ENTRY, (W - 4) / Math.max(1, in.size() - 1));
                return d.cx - (in.size() - 1) * step / 2 + in.indexOf(s) * step;
            }).toArray();
            net.lo = Math.min(net.from, Arrays.stream(net.to).min().getAsInt());
            net.hi = Math.max(net.from, Arrays.stream(net.to).max().getAsInt());
            nets.add(net);
        }
        return nets;
    }

    /** What it costs to draw a's horizontal piece above b's: crossings, and much more for lines on top of each other. */
    private static int cost(Net a, Net b) {
        int c = 0;
        for (int t : a.to) {
            if (t >= b.lo - 1 && t <= b.hi + 1) c++;
            if (Math.abs(t - b.from) < 2) c += 1000;
        }
        if (b.from >= a.lo - 1 && b.from <= a.hi + 1) c++;
        return c;
    }

    /** Gives every net with a horizontal piece a height and returns how many heights are used. */
    private static int tracks(List<Net> nets) {
        List<Net> order = new ArrayList<>(nets.stream().filter(net -> net.lo < net.hi).toList());
        boolean better = true;
        for (int round = 0; round < 30 && better; round++) {
            better = false;
            for (int i = 0; i < order.size(); i++) {
                Net net = order.remove(i);
                int bestAt = i, bestCost = total(order, net, i);
                for (int at = 0; at <= order.size(); at++) {
                    int c = total(order, net, at);
                    if (c < bestCost) {
                        bestCost = c;
                        bestAt = at;
                        better = true;
                    }
                }
                order.add(bestAt, net);
            }
        }
        int used = 0;
        for (int i = 0; i < order.size(); i++) {
            Net net = order.get(i);
            net.track = 0;
            for (int j = 0; j < i; j++) {
                Net o = order.get(j);
                if (o.lo <= net.hi + 2 && net.lo <= o.hi + 2) net.track = Math.max(net.track, o.track + 1);
            }
            used = Math.max(used, net.track + 1);
        }
        return used;
    }

    private static int total(List<Net> order, Net net, int at) {
        int c = 0;
        for (int i = 0; i < order.size(); i++) c += i < at ? cost(order.get(i), net) : cost(net, order.get(i));
        return c;
    }
}
