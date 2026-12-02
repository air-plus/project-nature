package projectnature.maps.planet;

import arc.graphics.Color;
import arc.math.Mathf;
import arc.math.geom.Vec3;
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

    public float seaLevel = 0.5f;
    public float shoreWidth = 0.02f;

    public Color landColor = Color.valueOf("545f5b");
    public Color oceanColor = Pal.water;

    public TerraPlanetGenerator() {}

    public TerraPlanetGenerator(int noiseSeed) {
        this.noiseSeed = noiseSeed;
    }

    public float rawHeight(Vec3 position) {
        return (float) Simplex.noise3d(
            noiseSeed, octaves, persistence, scale,
            5f + position.x, 5f + position.y, 5f + position.z
        );
    }

    @Override
    public float getHeight(Vec3 position) {
        return Mathf.max(rawHeight(position), seaLevel) * magnitude;
    }

    @Override
    public void getColor(Vec3 position, Color out) {
        float t = Mathf.clamp((rawHeight(position) - seaLevel) / shoreWidth);
        out.set(oceanColor).lerp(landColor, t);
    }
}
