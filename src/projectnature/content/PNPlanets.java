package projectnature.content;

import mindustry.type.Planet;
import mindustry.type.Weather;
import mindustry.content.Weathers;
import mindustry.graphics.g3d.SunMesh;
import mindustry.graphics.g3d.HexMesh;
import mindustry.graphics.g3d.MultiMesh;
import mindustry.graphics.g3d.HexSkyMesh;
import projectnature.maps.planet.TerraPlanetGenerator;
import arc.graphics.Color;
import mindustry.graphics.Pal;
import mindustry.world.meta.Env;

/**
 * 行星。
 *
 * @author air-plus
 * @version 1.0.0
 */
public class PNPlanets {
    /** 全部行星。 */
    public static Planet sol, terra;

    /** 加载全部行星。 */
    public static void load() {
        sol = new Planet("sol", null, 5f) {{
            bloom = true;
            accessible = false;

            meshLoader = () -> new SunMesh(
                this, 5, 5, 0.3, 1.7, 1.2, 1, 1.1f,
                Color.valueOf("999999"),
                Color.valueOf("b3b3b3"),
                Color.valueOf("cccccc"),
                Color.valueOf("e0e0e0"),
                Color.valueOf("f2f2f2"),
                Color.valueOf("ffffff")
            );
        }};

        // TODO: 添加类似埃里克尔的雾效。
        terra = new Planet("terra", sol, 1f, 3) {{
            alwaysUnlocked = true;
            iconColor = Color.valueOf("545f5b");

            generator = new TerraPlanetGenerator();
            defaultEnv = Env.terrestrial | Env.groundOil | Env.groundWater | Env.oxygen;
            allowLaunchToNumbered = false;
            allowLaunchSchematics = true;
            allowLaunchLoadout = true;
            startSector = 178;
            defaultCore = PNBlocks.coreArmored;
            landCloudColor = Color.valueOf("e0e0e0").a(0.8f);
            orbitRadius = 100f;
            atmosphereColor = Pal.water;
            atmosphereRadIn = 0.02f;
            atmosphereRadOut = 0.3f;

            meshLoader = () -> new HexMesh(this, 6);
            cloudMeshLoader = () -> new MultiMesh(
                new HexSkyMesh(
                    this, 114514, 0.15f, 0.14f, 5,
                    Color.valueOf("e0e0e0").a(0.8f),
                    2, 0.42f, 1f, 0.43f
                ),
                new HexSkyMesh(
                    this, 1919810, 0.6f, 0.15f, 5,
                    Color.valueOf("ffffff").a(0.8f),
                    2, 0.42f, 1.2f, 0.45f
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
