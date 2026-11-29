package projectnature.maps.planet;

import arc.graphics.Color;
import arc.math.Mathf;
import arc.math.geom.Vec3;
import arc.util.Tmp;
import arc.util.noise.Ridged;
import arc.util.noise.Simplex;
import mindustry.ai.Astar;
import mindustry.content.Blocks;
import mindustry.game.Schematics;
import mindustry.maps.generators.PlanetGenerator;
import mindustry.world.Block;
import mindustry.world.Tile;

import static mindustry.Vars.*;

/**
 * Terra 星球生成器：负责 (1) 星球球体的高度/颜色，(2) 每个扇区的地图生成。
 * 基于 Mindustry v7 (build 140+) 的 PlanetGenerator API，参考 SerpuloPlanetGenerator。
 */
public class TerraPlanetGenerator extends PlanetGenerator {
    /** 噪声缩放。 */
    float scl = 5f;
    /** 水位偏移。 */
    float waterOffset = 0.07f;

    /** 地形分层：[高度][温度] 近似，从低到高。 */
    Block[][] floors = {
        {Blocks.deepwater, Blocks.water, Blocks.sandWater},
        {Blocks.sand, Blocks.darksand, Blocks.grass},
        {Blocks.grass, Blocks.moss, Blocks.stone},
        {Blocks.stone, Blocks.basalt, Blocks.snow}
    };

    // ------------------------------------------------------------------
    // 1. 星球球体（行星界面看到的样子）
    // ------------------------------------------------------------------

    float rawHeight(Vec3 position) {
        position = Tmp.v33.set(position).scl(scl);
        return (Mathf.pow(Simplex.noise3d(seed, 7, 0.5f, 1f / 3f,
            position.x, position.y, position.z), 2.3f) + waterOffset) / (1f + waterOffset);
    }

    @Override
    public float getHeight(Vec3 position) {
        return Math.max(rawHeight(position), 0.12f);
    }

    @Override
    public Color getColor(Vec3 position) {
        Block block = getBlock(position);
        // 使用方块的地图颜色，并随机微调
        return Tmp.c1.set(block.mapColor).a(1f - block.albedo);
    }

    /** 根据球面位置决定地表方块（球体颜色和扇区地图共用）。 */
    Block getBlock(Vec3 position) {
        float height = rawHeight(position);
        Tmp.v31.set(position);
        position = Tmp.v33.set(position).scl(scl);

        // 纬度：越靠近两极越冷
        float latitude = Math.abs(position.y / scl);
        float temp = Mathf.clamp(1f - latitude * 1.2f
            + Simplex.noise3d(seed, 2, 0.6f, 1f / 4f, position.x, position.y + 999f, position.z) * 0.3f);

        int h = Mathf.clamp((int) (height * floors.length), 0, floors.length - 1);
        int t = Mathf.clamp((int) ((1f - temp) * floors[0].length), 0, floors[0].length - 1);

        return floors[h][t];
    }

    // ------------------------------------------------------------------
    // 2. 扇区地图生成
    // ------------------------------------------------------------------

    @Override
    protected void genTile(Vec3 position, TileGen tile) {
        tile.floor = getBlock(position);
        tile.block = tile.floor.asFloor().wall;

        // 用脊状噪声挖出通道/空地
        if (Ridged.noise3d(seed + 1, position.x, position.y, position.z, 2, 22f) > 0.31f) {
            tile.block = Blocks.air;
        }

        // 水面上不放墙
        if (tile.floor.isLiquid) {
            tile.block = Blocks.air;
        }
    }

    @Override
    protected void generate() {
        // 出生点放在地图中心附近的空地
        int spawnX = width / 2, spawnY = height / 2;
        Tile spawn = tiles.getn(spawnX, spawnY);

        // 清出一块空地并保证可通行
        int clear = 12;
        for (int dx = -clear; dx <= clear; dx++) {
            for (int dy = -clear; dy <= clear; dy++) {
                if (Mathf.within(dx, dy, clear)) {
                    Tile t = tiles.get(spawnX + dx, spawnY + dy);
                    if (t != null) {
                        if (t.floor().isLiquid) t.setFloor(Blocks.sand.asFloor());
                        t.setBlock(Blocks.air);
                    }
                }
            }
        }

        // 敌人出生点：放在对角
        Tile enemy = tiles.getn(width - 30, height - 30);
        enemy.setOverlay(Blocks.spawn);

        // 敌我之间打通一条路，避免被墙封死
        Astar.pathfind(spawn, enemy, t -> t.solid() ? 70 : 0, t -> !t.legSolid())
            .each(t -> {
                for (int dx = -2; dx <= 2; dx++) {
                    for (int dy = -2; dy <= 2; dy++) {
                        Tile n = tiles.get(t.x + dx, t.y + dy);
                        if (n != null && Mathf.within(dx, dy, 2f) && n.block().solid()) {
                            n.setBlock(Blocks.air);
                        }
                    }
                }
            });

        // 矿物
        pass((x, y) -> {
            if (floor.isLiquid || block != Blocks.air) return;
            float nx = x / (float) width * 40f, ny = y / (float) height * 40f;

            if (Simplex.noise2d(seed + 10, 3, 0.5f, 1f / 8f, nx, ny) > 0.78f) {
                ore = Blocks.oreCopper;
            } else if (Simplex.noise2d(seed + 11, 3, 0.5f, 1f / 8f, nx, ny) > 0.8f) {
                ore = Blocks.oreLead;
            } else if (Simplex.noise2d(seed + 12, 3, 0.5f, 1f / 7f, nx, ny) > 0.82f) {
                ore = Blocks.oreScrap;
            }
        });

        // 放置核心（取自星球 defaultCore / 发射载荷）
        Schematics.placeLaunchLoadout(spawnX, spawnY);

        // 敌方波次规则
        state.rules.waveSpacing = Mathf.lerp(60 * 65 * 2, 60f * 60f * 1f,
            Math.max(sector.threat - 0.4f, 0f));
        state.rules.waves = sector.info.waves = true;
        state.rules.winWave = sector.info.winWave = 10 + 5 * (int) Math.max(sector.threat * 10, 1);
    }

    // ------------------------------------------------------------------
    // 3. 其他可选覆盖
    // ------------------------------------------------------------------

    @Override
    public boolean allowLanding(mindustry.type.Sector sector) {
        return sector.planet.allowLaunchToNumbered || sector.hasBase();
    }
}
