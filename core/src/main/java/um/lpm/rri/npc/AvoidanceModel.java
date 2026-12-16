package um.lpm.rri.npc;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.FloatArray;

/**
 * Izogibanje v stilu
 * <a href="https://gist.github.com/fogleman/436e19a22f570f1cce2f">fogleman/collision avoidance</a>.
 * Vsak premikajoči se krogec gre proti svojemu cilju, hkrati pa ga odbijajo sosedje in ovire.
 */
public class AvoidanceModel {
    private static final float SPEED = 100f;
    private static final float ARRIVE = 10f;
    private static final float FOLLOW_OFFSET = 10f;
    private static final int TRAIL_POINTS = 64;

    public static final int FOLLOWERS = 4;
    public static final int NPCS = 36;

    public final Array<Agent> agents = new Array<>();

    private float width = 1f;
    private float height = 1f;

    public void setFieldSize(float width, float height) {
        this.width = Math.max(1f, width);
        this.height = Math.max(1f, height);
        for (int i = 0; i < agents.size; i++) {
            clamp(agents.get(i));
        }
    }

    public void populate() {
        agents.clear();
        addGroup(Kind.LEADER, 1, false);
        addGroup(Kind.FOLLOWER, FOLLOWERS, false);
        addGroup(Kind.NPC, NPCS, false);
        addObstacles(5, 3, 2);
        retargetMovers();
    }

    /** Razmeče vse krogce in na novo izžreba število vsake vrste ovir. */
    public void shake() {
        int small = MathUtils.random(0, 12);
        int medium = MathUtils.random(0, 7);
        int large = MathUtils.random(0, 3);
        if (small + medium + large == 0) {
            small = MathUtils.random(3, 8);
        }

        Array<Agent> moving = new Array<>();
        for (int i = 0; i < agents.size; i++) {
            Agent agent = agents.get(i);
            if (agent.kind.mobile) moving.add(agent);
        }
        agents.clear();
        for (int i = 0; i < moving.size; i++) {
            Agent agent = moving.get(i);
            scatter(agent);
            resetTrail(agent);
            agents.add(agent);
        }
        addObstacles(small, medium, large);
        retargetMovers();
    }

    public void setLeaderTarget(float x, float y) {
        Agent leader = leader();
        if (leader == null) return;
        leader.targetX = MathUtils.clamp(x, leader.kind.radius, width - leader.kind.radius);
        leader.targetY = MathUtils.clamp(y, leader.kind.radius, height - leader.kind.radius);
    }

    public Agent leader() {
        return find(Kind.LEADER);
    }

    public int count(Kind kind) {
        int n = 0;
        for (int i = 0; i < agents.size; i++) {
            if (agents.get(i).kind == kind) n++;
        }
        return n;
    }

    public void update(float dt) {
        if (dt <= 0f) return;
        if (dt > 0.05f) dt = 0.05f;

        aimFollowers();

        for (int i = 0; i < agents.size; i++) {
            Agent agent = agents.get(i);
            if (agent.kind.mobile) steer(agent);
        }
        for (int i = 0; i < agents.size; i++) {
            Agent agent = agents.get(i);
            if (!agent.kind.mobile) continue;
            float scale = Math.min(1f, 0.2f + agent.steerMag * 0.8f);
            float step = dt * SPEED * agent.speed * scale;
            agent.x += MathUtils.cos(agent.steerAngle) * step;
            agent.y += MathUtils.sin(agent.steerAngle) * step;
            clamp(agent);
            if (agent.kind != Kind.FOLLOWER && arrived(agent)) {
                pickTarget(agent);
            }
            if (agent.kind.trail) pushTrail(agent);
        }
    }

    private void aimFollowers() {
        Agent leader = leader();
        if (leader == null) return;
        float dx = leader.targetX - leader.x;
        float dy = leader.targetY - leader.y;
        float len = (float) Math.hypot(dx, dy);
        float x = leader.x;
        float y = leader.y;
        if (len > 0.001f) {
            x += dx / len * FOLLOW_OFFSET;
            y += dy / len * FOLLOW_OFFSET;
        }
        for (int i = 0; i < agents.size; i++) {
            Agent agent = agents.get(i);
            if (agent.kind != Kind.FOLLOWER) continue;
            agent.targetX = x;
            agent.targetY = y;
        }
    }

    /**
     * Smer proti cilju (enotski vektor) plus odboj od vsakega soseda in vsake ovire:
     * odboj = padding² / razdalja² v smeri stran od soseda.
     */
    private void steer(Agent agent) {
        float dx = agent.targetX - agent.x;
        float dy = agent.targetY - agent.y;
        float len = (float) Math.hypot(dx, dy);
        if (len > 0.001f) {
            dx /= len;
            dy /= len;
        } else {
            dx = 1f;
            dy = 0f;
        }

        for (int i = 0; i < agents.size; i++) {
            Agent other = agents.get(i);
            if (other == agent) continue;
            float ox = agent.x - other.x;
            float oy = agent.y - other.y;
            float dist = (float) Math.hypot(ox, oy);
            if (dist < 0.001f) {
                ox = 1f;
                oy = 0f;
                dist = 1f;
            } else if (dist < 1f) {
                ox /= dist;
                oy /= dist;
                dist = 1f;
            } else {
                ox /= dist;
                oy /= dist;
            }
            float push = (other.padding * other.padding) / (dist * dist);
            dx += ox * push;
            dy += oy * push;
        }

        agent.steerMag = (float) Math.hypot(dx, dy);
        agent.steerAngle = (float) Math.atan2(dy, dx);
    }

    private void addGroup(Kind kind, int count, boolean scattered) {
        for (int i = 0; i < count; i++) {
            Agent agent = create(kind);
            if (scattered) scatter(agent);
            else placeOnRing(agent);
            resetTrail(agent);
            agents.add(agent);
        }
    }

    private void addObstacles(int small, int medium, int large) {
        addGroup(Kind.SMALL, small, true);
        addGroup(Kind.MEDIUM, medium, true);
        addGroup(Kind.LARGE, large, true);
    }

    private Agent create(Kind kind) {
        Agent agent = new Agent(kind);
        if (kind.mobile) {
            agent.speed = MathUtils.random(0.55f, 1.35f);
            agent.padding = kind.padding * MathUtils.random(0.85f, 1.2f);
        } else {
            agent.speed = 0f;
            agent.padding = kind.padding;
        }
        return agent;
    }

    private void placeOnRing(Agent agent) {
        float cx = width * 0.5f;
        float cy = height * 0.5f;
        float ring = Math.min(width, height) * 0.4f;
        for (int attempt = 0; attempt < 24; attempt++) {
            float angle = MathUtils.random(MathUtils.PI2);
            agent.x = cx + MathUtils.cos(angle) * ring;
            agent.y = cy + MathUtils.sin(angle) * ring;
            if (farEnough(agent)) {
                clamp(agent);
                return;
            }
        }
        clamp(agent);
    }

    private void scatter(Agent agent) {
        float margin = agent.kind.radius + 2f;
        float maxX = Math.max(margin + 1f, width - margin);
        float maxY = Math.max(margin + 1f, height - margin);
        for (int attempt = 0; attempt < 30; attempt++) {
            agent.x = MathUtils.random(margin, maxX);
            agent.y = MathUtils.random(margin, maxY);
            if (farEnough(agent)) {
                clamp(agent);
                return;
            }
        }
        clamp(agent);
    }

    private boolean farEnough(Agent agent) {
        float gap = agent.kind.radius + 2f;
        for (int i = 0; i < agents.size; i++) {
            Agent other = agents.get(i);
            float need = gap + other.kind.radius;
            float dx = agent.x - other.x;
            float dy = agent.y - other.y;
            if (dx * dx + dy * dy < need * need) return false;
        }
        return true;
    }

    /** Novi cilji šele, ko ovire že stojijo, sicer padejo nanje. */
    private void retargetMovers() {
        for (int i = 0; i < agents.size; i++) {
            Agent agent = agents.get(i);
            if (agent.kind.mobile && agent.kind != Kind.FOLLOWER) pickTarget(agent);
        }
    }

    /**
     * Cilj mora biti zunaj odboja ovire, sicer se agent ustavi pred njo
     * in nikoli ne pride v doseg prihoda.
     */
    private void pickTarget(Agent agent) {
        float margin = 16f;
        float maxX = Math.max(margin + 1f, width - margin);
        float maxY = Math.max(margin + 1f, height - margin);
        float cx = width * 0.5f;
        float cy = height * 0.5f;
        float ring = Math.min(width, height) * 0.4f;
        float bestX = cx;
        float bestY = cy;
        float bestSlack = -Float.MAX_VALUE;

        for (int attempt = 0; attempt < 64; attempt++) {
            float x;
            float y;
            if (attempt < 24) {
                float angle = MathUtils.random(MathUtils.PI2);
                x = cx + MathUtils.cos(angle) * ring;
                y = cy + MathUtils.sin(angle) * ring;
            } else {
                x = MathUtils.random(margin, maxX);
                y = MathUtils.random(margin, maxY);
            }
            float slack = targetSlack(x, y);
            if (slack >= 0f) {
                agent.targetX = x;
                agent.targetY = y;
                return;
            }
            if (slack > bestSlack) {
                bestSlack = slack;
                bestX = x;
                bestY = y;
            }
        }
        agent.targetX = bestX;
        agent.targetY = bestY;
    }

    /** Koliko je točka zunaj odboja najbližje ovire. Negativno pomeni, da je cilj nedosegljiv. */
    private float targetSlack(float x, float y) {
        float slack = Float.MAX_VALUE;
        for (int i = 0; i < agents.size; i++) {
            Agent other = agents.get(i);
            if (other.kind.mobile) continue;
            float dx = x - other.x;
            float dy = y - other.y;
            float gap = (float) Math.hypot(dx, dy) - other.padding - ARRIVE;
            if (gap < slack) slack = gap;
        }
        return slack;
    }

    private boolean arrived(Agent agent) {
        float dx = agent.x - agent.targetX;
        float dy = agent.y - agent.targetY;
        return dx * dx + dy * dy < ARRIVE * ARRIVE;
    }

    private void clamp(Agent agent) {
        float r = agent.kind.radius;
        agent.x = MathUtils.clamp(agent.x, r, Math.max(r, width - r));
        agent.y = MathUtils.clamp(agent.y, r, Math.max(r, height - r));
    }

    private void resetTrail(Agent agent) {
        agent.trail.clear();
        if (agent.kind.trail) {
            agent.trail.add(agent.x);
            agent.trail.add(agent.y);
        }
    }

    private void pushTrail(Agent agent) {
        FloatArray trail = agent.trail;
        if (trail.size >= 2) {
            float lx = trail.get(trail.size - 2);
            float ly = trail.get(trail.size - 1);
            float dx = agent.x - lx;
            float dy = agent.y - ly;
            if (dx * dx + dy * dy < 100f) return;
        }
        if (trail.size >= TRAIL_POINTS * 2) trail.removeRange(0, 1);
        trail.add(agent.x);
        trail.add(agent.y);
    }

    private Agent find(Kind kind) {
        for (int i = 0; i < agents.size; i++) {
            Agent agent = agents.get(i);
            if (agent.kind == kind) return agent;
        }
        return null;
    }
}
