package projectnature.maps.planet;

import arc.graphics.Color;
import arc.math.Mathf;
import arc.math.geom.Vec3;
import arc.util.Tmp;
import arc.util.noise.Simplex;
import mindustry.maps.generators.PlanetGenerator;
import mindustry.graphics.Pal;

/**
 * 泰拉行星生成器。
 *
 * @author air-plus
 * @version 1.0.0
 */
public class TerraPlanetGenerator extends PlanetGenerator {
    public int noiseSeed = 114514;

    public int octaves = 3;
    public float persistence = 0.5f, scale = 1f, magnitude = 1f;

    public int colorOctaves = 1;
    public float colorPersistence = 0.5f, colorScale = 1f, colorThreshold = 0.5f;

    public Color color1 = Color.valueOf("545f5b");
    public Color color2 = Pal.water;

    public TerraPlanetGenerator() {}

    public TerraPlanetGenerator(int noiseSeed) {
        this.noiseSeed = noiseSeed;
    }

    @Override
    public float getHeight(Vec3 position) {
        return (float) Simplex.noise3d(
            noiseSeed, octaves, persistence, scale,
            5f + position.x, 5f + position.y, 5f + position.z
        ) * magnitude;
    }

    @Override
    public Color getColor(Vec3 position) {
        double n = Simplex.noise3d(
            noiseSeed, colorOctaves, colorPersistence, colorScale,
            5f + position.x, 5f + position.y, 5f + position.z
        );
        return Tmp.c1.set(color1).lerp(color2, Mathf.clamp((float) n - colorThreshold));
    }
}
