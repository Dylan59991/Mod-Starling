package fr.dylan59991.starling;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Objects;

/** Check the packaged GeckoLib resources against the stable bestiary IDs. */
final class ModelChecks {
    private static InputStream resource(String name) {
        return Objects.requireNonNull(ModelChecks.class.getResourceAsStream("/assets/starling/" + name), name);
    }

    private static JsonObject json(String name) throws IOException {
        try (var reader = new InputStreamReader(resource(name), StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }

    private static void image(String name, int size) throws IOException {
        try (var stream = resource(name)) {
            var image = ImageIO.read(stream);
            assert image != null && image.getWidth() == size && image.getHeight() == size : name;
        }
    }

    static void run() {
        for (int id = 0; id < Bestiary.COUNT; id++) {
            try {
                check(id);
            } catch (IOException | RuntimeException | AssertionError e) {
                throw new AssertionError("Invalid assets for pet " + id, e);
            }
        }
        try {
            for(int egg=6;egg<=7;egg++) image("textures/gui/festive/egg"+egg+".png",160);
            for(int p=60;p<180;p++) {
                image("textures/gui/festive/gear"+p+".png",160);
                image("textures/entity/gear/"+p+".png",128);
                var gear=json("geo/gear/"+p+".geo.json").getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
                assert gear.getAsJsonObject("description").get("identifier").getAsString().equals("geometry.starling_gear_"+p);
                assert gear.getAsJsonArray("bones").get(0).getAsJsonObject().getAsJsonArray("cubes").size()>0;
            }
        } catch(IOException e) { throw new AssertionError("Invalid holiday art",e); }
        System.out.println("GeckoLib assets checked for " + Bestiary.COUNT + " pets");
    }

    private static void check(int id) throws IOException {
        image("textures/gui/" + PetArt.portraitPath(id) + ".png", 160);
        image("textures/entity/pets/" + id + ".png", 128);
        var model = json("geo/pets/" + id + ".geo.json")
                .getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
        var description = model.getAsJsonObject("description");
        assert description.get("identifier").getAsString().equals("geometry.starling_" + id);
        assert description.get("texture_width").getAsInt() == 128;
        assert description.get("texture_height").getAsInt() == 128;
        var names = new HashSet<String>();
        int cubes = 0;
        for (var entry : model.getAsJsonArray("bones")) {
            var bone = entry.getAsJsonObject();
            String name = bone.get("name").getAsString();
            // The exporter emits parents before children, so a forward reference is invalid.
            if (bone.has("parent")) assert names.contains(bone.get("parent").getAsString());
            else assert name.equals("root");
            assert names.add(name);
            for (var part : bone.getAsJsonArray("cubes")) {
                cubes++;
                var uv = part.getAsJsonObject().getAsJsonArray("uv");
                var size = part.getAsJsonObject().getAsJsonArray("size");
                int u = uv.get(0).getAsInt(), v = uv.get(1).getAsInt();
                int w = size.get(0).getAsInt(), h = size.get(1).getAsInt(), d = size.get(2).getAsInt();
                assert w > 0 && h > 0 && d > 0;
                assert u >= 0 && v >= 0 && u + 2 * (w + d) <= 128 && v + h + d <= 128;
            }
        }
        assert cubes > 0 && names.contains("body");
        var animations = json("animations/pets/" + id + ".animation.json").getAsJsonObject("animations");
        for (String action : new String[]{"idle", "move", "attack"}) {
            var clip = animations.getAsJsonObject("animation.familier." + action);
            assert clip.get("animation_length").getAsDouble() > 0;
            assert clip.get("loop").getAsBoolean() == !action.equals("attack");
            var tracks = clip.getAsJsonObject("bones").keySet();
            assert !tracks.isEmpty() && names.containsAll(tracks);
        }
    }
}
