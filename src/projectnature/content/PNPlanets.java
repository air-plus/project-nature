package projectnature.content;

import mindustry.type.Planet;
import mindustry.type.Weather;
import mindustry.content.Weathers;
import projectnature.maps.planet.TerraPlanetGenerator;
import mindustry.graphics.g3d.SunMesh;
import mindustry.graphics.g3d.NoiseMesh;
import mindustry.graphics.g3d.MultiMesh;
import mindustry.graphics.g3d.HexSkyMesh;
import arc.graphics.Color;
import mindustry.graphics.Pal;
import mindustry.game.Team;
import mindustry.world.meta.Env;

/**
 * 行星。
 *
 * @author air-plus
 * @version 1.0.0
 */
public class PNPlanets {
    /** 全部行星。 */
    public static Planet sol, terra, luna;

    /** 加载全部行星。 */
    public static void load() {
        sol = new Planet("sol", null, 5f) {{
            accessible = false;

            meshLoader = () -> new SunMesh(
                this, 5, 4, 0.5, 2, 1.5, 1, 1.2f,
                Color.valueOf("ffaa00"),
                Color.valueOf("ffdd55"),
                Color.valueOf("ffffcc")
            );
        }};

        // TODO：添加类似埃里克尔的雾效。
        terra = new Planet("terra", sol, 1f, 3) {{
            alwaysUnlocked = true;
            iconColor = Color.valueOf("545f5b");

            generator = new TerraPlanetGenerator();
            defaultEnv = Env.terrestrial | Env.groundOil | Env.groundWater | Env.oxygen;
            allowLaunchToNumbered = true;
            startSector = 132;
            defaultCore = PNBlocks.coreArmored;
            landCloudColor = Color.valueOf("e0e0e0").a(0.5f);
            orbitRadius = 100f;
            atmosphereColor = Pal.water;

            meshLoader = () -> new MultiMesh(
                new NoiseMesh(
                    this, 114514, 5, radius, 3, 0.5f, 1f, 1f,
                    Color.valueOf("545f5b"),
                    Pal.water,
                    1, 0.5f, 1f, 0.5f
                ),
                new NoiseMesh(
                    this, 1919810, 5, radius, 3, 0.5f, 1f, 1f,
                    Color.valueOf("545f5b"),
                    Pal.water,
                    1, 0.5f, 1f, 0.5f
                )
            );
            cloudMeshLoader = () -> new MultiMesh(
                new HexSkyMesh(
                    this, 114514, 1f, 0.1f, 5,
                    Color.valueOf("e0e0e0").a(0.5f),
                    4, 0.5f, 1.2f, 0.4f
                ),
                new HexSkyMesh(
                    this, 1919810, 1f, 0.15f, 5,
                    Color.valueOf("ffffff").a(0.8f),
                    4, 0.5f, 1.2f, 0.4f
                )
            );

            ruleSetter = r -> {
                r.waveTeam = PNTeam.bioed;
                r.placeRangeCheck = true;
                r.derelictRepair = true;
                r.coreDestroyClear = true;
                r.weather.add(
                    new Weather.WeatherEntry(Weathers.rain) {{
                        always = true;
                    }}
                );
            };
        }};
    }
}
