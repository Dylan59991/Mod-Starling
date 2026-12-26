// From the repository root with Node and pngjs 7. Geometry in Minecraft pixels.
// The material atlas is shared by the Java models and their Blockbench projects.
const fs = require("fs"),
  { PNG } = require("pngjs");
const root = "src/main/resources/assets/starling/";
function write(path, data) {
  fs.writeFileSync(root + path + ".json", JSON.stringify(data) + "\n");
}
const list = (dir) =>
  fs
    .readdirSync(root + dir)
    .filter((f) => f.endsWith(".json"))
    .map((f) => f.slice(0, -5));
const read = (path) => JSON.parse(fs.readFileSync(root + path + ".json"));
const atlas = new PNG({ width: 128, height: 128 });
let seed = 21317;
const random = () =>
  (seed = (Math.imul(seed, 1664525) + 1013904223) >>> 0) / 4294967296;
const materials = {};
function paint(name, palette, shade) {
  const id = Object.keys(materials).length;
  const u = id % 8,
    v = id >> 3;
  if (v >= 8) throw Error(name);
  materials[name] = [2 * u, 2 * v, 2 * u + 2, 2 * v + 2];
  const colors = palette
    .split(" ")
    .map((hex) => Buffer.from(hex === "-" ? "00000000" : hex + "ff", "hex"));
  for (let y = 0; y < 16; y++)
    for (let x = 0; x < 16; x++) {
      let edge = Math.min(x, y, 15 - x, 15 - y);
      let tone = shade(x, y, edge, random());
      colors[Math.min(colors.length - 1, Math.max(0, Math.floor(tone)))].copy(
        atlas.data,
        4 * ((v * 16 + y) * 128 + u * 16 + x)
      );
    }
}
const palettes = {
  gold: "693211 a4561a d68927 f9ba46 ffdf79 fff5c1",
  iron: "211c2c 453e4b 645862 958b8a c5bbaf fff4de",
  slate: "120f21 211c32 363349 4e4e67 726d89 b0a5ba",
  oak: "401c0b 663013 894815 ad6826 d69243 ffcc75",
  cream: "784530 a87654 b89773 e9ce99 fff1cf fffff5",
  green: "073e2c 09713c 21bd59 71f53c cdff76 f5ffed",
  leaf: "163411 2a560b 50820f 85b912 b8df24 efff72",
  aqua: "102869 1353b4 138be5 40cdff 95f7ff f6ffff",
  lilac: "33115d 6718a8 9935e2 c86aff f49bff fff3ff",
  pink: "801650 b52987 e74aa1 ff8dec ffbde9 fff5ff",
  red: "621026 a21430 e52630 ff584b ff9c80 fffbeb",
  amber: "9c3704 e57000 fba400 ffce0d fff265 ffffd5",
  mint: "03404a 037a82 09b59b 38fbd3 adffbc ffffff",
  blue: "0d1750 192493 2b50d3 3b8aff 89c1ff e0fdff",
  pearl: "592871 9851b3 ba8fdb e3befc fff1ff ffffff",
  violet: "1c0c40 3d1189 6427b8 9554ef cda0ff ffeeff",
};
const bevel = (x, y, e, t) =>
  e === 0
    ? x === 0 || y === 0
      ? 4
      : 0
    : e === 1
    ? x === 1 || y === 1
      ? 5
      : 1
    : 2 + ((x + y) % 11 < 4 ? 1 : 0) + t * 1.3 - y / 21;
for (const [name, pal] of Object.entries(palettes)) {
  paint(name, pal, bevel);
  if (["gold", "iron", "slate", "oak", "cream", "leaf"].includes(name))
    continue;
  paint(name + "Gem", pal, (x, y, e, t) => {
    let a = Math.abs(x - 7.5);
    if ((x === 5 && Math.abs(y - 5) < 4) || (y === 5 && Math.abs(x - 5) < 4))
      return 5;
    if (e === 0) return x === 0 || y === 0 ? 4 : 1;
    return (
      (a < y * 0.54 ? (x < 8 ? 4 : 3) : y > 8 ? 1 : 2) +
      (x + y < 10 ? 1 : 0) +
      t * 0.7
    );
  });
  paint(name + "Fruit", pal, (x, y, e, t) => {
    if ((x - 5) ** 2 + (y - 4) ** 2 < 6) return 5;
    if (x === 10 && y === 9) return 4;
    return 4.7 - Math.hypot((x - 7) * 0.8, y - 6) * 0.43 + t * 0.85;
  });
}
for (let n of ["gold", "iron", "oak"])
  paint(n + "Bolt", palettes[n], (x, y, e, t) => {
    let r = Math.hypot(x - 7.5, y - 7.5);
    return r > 4 ? bevel(x, y, e, t) : r > 3 ? 0 : y < 7 ? 5 : y < 9 ? 3 : 1;
  });
paint("boards", palettes.oak, (x, y, e, t) =>
  x % 4 === 0
    ? 0
    : x % 4 === 1
    ? 3 + t
    : (Math.sin(y * 0.6 + x) + 1) * 0.52 + 1 + t
);
paint(
  "bark",
  palettes.oak,
  (x, y, e, t) => Math.sin(x * 5 + y * 0.3) + 1.4 + t
);
paint(
  "moss",
  palettes.leaf,
  (x, y, e, t) =>
    3.7 - y * 0.16 + Math.sin((x >> 1) * 3 + (y >> 1) * 4) * 0.83 + t * 1.25
);
paint("frond", palettes.leaf, (x, y, e, t) =>
  x === 7 || x === 8
    ? 4
    : y % 5 === Math.abs(x - 8) % 5
    ? 3
    : 3.3 - y * 0.15 + t * 1.4
);
paint("soil", palettes.oak, (x, y, e, t) => (e === 0 ? 0 : t * 2.7));
paint("glass", "- 78becb a7ddee ecffff", (x, y, e, t) =>
  e === 0 ? 2 : x + y === 8 || x + y === 11 || x + y === 24 ? 3 : 0
);
paint("paper", palettes.cream, (x, y, e, t) =>
  e < 1 ? 1 : e > 2 && y % 3 === 0 && x < 12 + (y % 2) ? 1 : 4 + t
);
paint("cap", palettes.lilac, (x, y, e, t) =>
  [
    [4, 4],
    [12, 7],
    [7, 12],
  ].some(([u, v]) => (x - u) ** 2 + (y - v) ** 2 < 5)
    ? 5
    : 4 - y * 0.14 + t
);
paint("root", palettes.oak, (x, y, e, t) => {
  if (
    (((x < 6 && x > 1) || (x > 9 && x < 14)) &&
      y >= 4 + Math.floor(Math.min(x, 15 - x) / 2) &&
      y <= 8) ||
    (y >= 10 && y < 13 && x >= 6 && x < 10)
  )
    return 0;
  return e === 0 ? 1 : 4 - y * 0.094 + t * 1.2;
});
for (const [sym, pat] of Object.entries({
  sprout: [
    "000000000",
    "000000011",
    "110001111",
    "111011110",
    "011111100",
    "001110000",
    "000010000",
    "000010000",
    "000000000",
  ],
  seal: [
    "000010000",
    "000111000",
    "001010100",
    "010111010",
    "111101111",
    "010111010",
    "001010100",
    "000111000",
    "000010000",
  ],
  rune: [
    "000010000",
    "001111100",
    "001000100",
    "001110100",
    "001010000",
    "001011100",
    "001000100",
    "001111100",
    "000010000",
  ],
}))
  for (let n of ["green", "aqua", "lilac", "amber"]) {
    paint(
      sym + n,
      "14121c 282530 " +
        palettes[n].split(" ").slice(0, 5).join(" ") +
        " ffffff",
      (x, y, e, t) => {
        let i = Math.round((x - 1) * 0.61),
          j = Math.round((y - 1) * 0.61);
        return e === 0
          ? 0
          : pat[j]?.[i] === "1"
          ? 6 + t * 1.7
          : Math.max(1, 4.7 - Math.hypot(x - 8, y - 8) * 0.48 + t * 0.7);
      }
    );
  }
fs.writeFileSync(
  root + "textures/block/syl_workshop.png",
  PNG.sync.write(atlas)
);
const sides = ["north", "south", "east", "west", "up", "down"],
  signs = [-1, 1];
const round = (n) => Math.round(n * 1000) / 1000;
const transform = (rotation, s, translation = [0, 0, 0]) => ({
  rotation,
  translation,
  scale: [s, s, s],
});
const gui = transform([28, 215, 0], 0.59);
// Keep the full face of a short machine above the hotbar in first person.
const heldBlock = {
  firstperson_righthand: transform([8, 225, 0], 0.345, [0, 4.3, 0]),
  firstperson_lefthand: transform([8, 45, 0], 0.345, [0, 4.3, 0]),
};
function model() {
  return {
    parent: "minecraft:block/block",
    ambientocclusion: false,
    render_type: "minecraft:cutout",
    textures: { mat: "starling:block/syl_workshop", particle: "#mat" },
    elements: [],
    display: { gui, ...heldBlock },
  };
}
let m;
function box(x, y, z, w, h, d, mat, angle = 0, axis = "z", top = mat) {
  let faces = {};
  for (let side of sides) {
    let material = side === "up" || side === "down" ? top : mat;
    if (material.startsWith("#"))
      faces[side] = { texture: material, uv: [0, 0, 16, 16] };
    else {
      if (!materials[material]) throw Error(material);
      faces[side] = { texture: "#mat", uv: materials[material] };
      if (/Gem$|^seal|^rune|^sprout/.test(material))
        faces[side].forge_data = { block_light: 12, sky_light: 10 };
    }
  }
  let c = {
    from: [x - w / 2, y, z - d / 2].map(round),
    to: [x + w / 2, y + h, z + d / 2].map(round),
    faces,
  };
  if (angle) c.rotation = { origin: [x, y + h / 2, z].map(round), angle, axis };
  m.elements.push(c);
  return c;
}
function square(y, w, h, mat, top = mat) {
  box(8, y, 8, w, h, w, mat, 0, "z", top);
}
function corners(f, r = 5.75) {
  for (let i of signs) for (let j of signs) f(8 + i * r, 8 + j * r);
}
function chassis(h = 10, skin = "sproutgreen", frame = "iron", trim = "gold") {
  square(0, 13.8, 1.4, frame);
  square(1.4, 12.9, h - 2.8, skin, "slate");
  square(h - 1.4, 13.8, 1.4, frame);
  corners((x, z) => {
    box(x, 0.2, z, 2, h - 0.4, 2, frame);
    for (let y of [0, h - 2.5]) box(x, y, z, 3.3, 2.5, 3.3, trim + "Bolt");
  });
}
function jewel(x, y, z, size, h, color) {
  let mat = color + "Gem";
  box(x, y, z, size, h * 0.7, size, mat);
  box(x, y + h * 0.63, z, size * 0.72, h * 0.24, size * 0.72, mat);
  box(x, y + h * 0.84, z, size * 0.39, h * 0.16, size * 0.39, mat);
}
function sprig(x, y, z, s = 1) {
  box(x, y, z, s, s * 4, s, "leaf");
  for (let j of signs)
    box(x + j * 1.25 * s, y + s, z, 1.7 * s, 3 * s, 1.5 * s, "frond", -j * 45);
}
function ring(y, r, mat, width = 1.5, h = 1.5) {
  for (let j of signs) {
    box(8, y, 8 + j * r, 2 * r + width, h, width, mat);
    box(8 + j * r, y, 8, width, h, 2 * r - width, mat);
  }
}
function book(x, y, z) {
  for (let j of signs) {
    box(x + j * 2.6, y, z, 5.6, 0.8, 7.9, "oak", 22.5 * j);
    box(
      x + j * 2.35,
      y + 0.65,
      z,
      4.9,
      1,
      7.1,
      "cream",
      22.5 * j,
      "z",
      "paper"
    );
  }
}
function machine(i) {
  m = model();
  switch (i) {
    case 0:
    case 12: {
      let high = i === 0;
      chassis(high ? 10 : 7, high ? "sproutgreen" : "sealaqua");
      if (!high) {
        ring(0.1, 6.6, "iron", 2.4, 3.6);
        corners((x, z) => box(x, 0, z, 4, 5, 4, "iron"));
      }
      square(high ? 10 : 7, 7, 1, "slate");
      jewel(8, high ? 11 : 8, 8, 4.5, high ? 5 : 7, high ? "green" : "aqua");
      break;
    }
    case 1: {
      box(8, 0, 8, 15, 3.5, 14, "boards", 0, "z", "aqua");
      for (let j of signs) {
        box(8 + j * 6, 2, 8, 2, 6, 3, "bark");
        box(8 + j * 6, 7, 8, 2.5, 2.5, 3.5, "goldBolt");
      }
      box(8, 7.5, 8, 15.8, 1.6, 1.6, "iron");
      for (let j = 0; j < 16; j++) {
        let a = (Math.PI * j) / 8,
          y = 8.5 + 6 * Math.cos(a),
          z = 8 + 6 * Math.sin(a),
          angle = [0, 22.5, 45, -22.5][j % 4],
          vertical = (j + 1) % 8 >= 4;
        box(
          8,
          y - 0.55,
          z,
          6,
          vertical ? 2.54 : 1.1,
          vertical ? 1.1 : 2.54,
          "boards",
          angle,
          "x"
        );
        for (let side of signs)
          box(
            8 + side * 3.1,
            y - 0.72,
            z,
            1,
            vertical ? 2.6 : 1.44,
            vertical ? 1.44 : 2.6,
            j % 2 ? "oak" : "gold",
            angle,
            "x"
          );
      }
      for (let a of [-45, 0, 45]) box(8, 2.5, 8, 2, 12, 1, "oak", a, "x");
      box(8, 8, 8, 2, 1, 12, "oak");
      box(8, 7, 8, 9, 3, 3, "goldBolt");
      box(8, 5.8, 3, 4.7, 1.2, 5, "aqua");
      for (let j of [-1, 0, 1])
        box(8 + 1.5 * j, 1, 1.1, 1.5, 6, 1.6, j ? "aqua" : "aquaGem");
      box(8, 0, 1, 6, 1, 2, "aqua");
      break;
    }
    case 2:
    case 9: {
      let frame = i === 2 ? "iron" : "oak";
      box(8, 0, 10.5, 13, 10, 9, "sproutgreen", 0, "z", "moss");
      for (let j of signs) {
        box(8 + 6 * j, 0, 10.5, 1.6, 11, 10, frame);
        box(8 + 5 * j, 1.7, 4.3, 1.7, 2, 9, "gold", -22.5, "x");
        box(8 + 6 * j, 9, 10.5, 2, 2, 10, "goldBolt");
      }
      box(
        8,
        8,
        10.3,
        12,
        2.2,
        9,
        "gold",
        i === 9 ? -22.5 : 0,
        "x",
        "sproutgreen"
      );
      box(8, 4, 6, 10, 3.4, 1, "slate");
      box(8, 0.8, 4, 9, 1.8, 7, "boards", -22.5, "x", "moss");
      for (let j = 0; j < 5; j++)
        box(
          4.6 + j * 1.7,
          2,
          4,
          1.5,
          1.5,
          6,
          j % 2 ? "leaf" : i === 9 ? "amber" : "green",
          -22.5,
          "x"
        );
      box(8, 0, 1, 11, 1.8, 1.6, "gold");
      break;
    }
    case 3:
    case 10:
    case 11:
    case 15: {
      let h = i === 15 ? 15 : i === 11 ? 9 : 12;
      chassis(
        h,
        i === 10 ? "moss" : i === 11 ? "seallilac" : "boards",
        "oak",
        i === 10 ? "iron" : "gold"
      );
      square(
        h - 0.1,
        11,
        0.4,
        i === 11 ? "soil" : i === 10 ? "moss" : "boards"
      );
      if (i === 11) sprig(8, h, 8, 1.4);
      if (i === 3) {
        box(8, 3, 1.4, 6, 6, 0.7, "sproutgreen");
        for (let j of [9, 11, 12.5])
          box(j, 7 + (j % 3), 8, 1.3, 5 - (j % 3), 14, "moss");
      }
      if (i === 10) {
        square(4, 14, 1, "oak");
        square(11, 10, 2.5, "moss");
      }
      if (i === 15)
        for (let j of signs)
          for (let k = 0; k < 3; k++) {
            box(8 + j * 2.56, 1.5 + k * 4, 1.35, 5, 3.9, 0.9, "oak");
            box(
              8 + j * 2.56,
              2.1 + k * 4,
              0.75,
              2.5,
              2.4,
              0.8,
              k === 2 ? "sproutgreen" : "goldBolt"
            );
          }
      break;
    }
    case 4:
      chassis(4, "sproutgreen", "oak");
      square(4, 9, 1, "greenGem");
      for (let j of signs)
        for (let k of signs) box(8 + j * 3, 5, 8 + k * 3, 2, 8, 2, "greenGem");
      square(5, 4, 8, "green");
      square(13, 11, 1.6, "iron");
      corners((x, z) => box(x, 12.4, z, 3, 2.6, 3, "goldBolt"), 4.3);
      square(14.6, 2.6, 1.4, "greenGem");
      break;
    case 5:
    case 8:
      chassis(i === 5 ? 9 : 12, "runelilac", "slate", "iron");
      square(i === 5 ? 9 : 12, 10, 1, "lilacGem");
      if (i === 5) book(8, 11, 8);
      else {
        ring(13, 4.4, "slate");
        square(13, 5, 1, "seallilac");
        for (let j of signs) box(8 + j * 6.6, 5, 8, 1, 6, 3, "lilacGem");
      }
      break;
    case 6:
      chassis(4, "sproutgreen", "oak");
      square(4, 12, 0.6, "soil");
      corners((x, z) => {
        sprig(x, 4.6, z, 1.18);
        box(x, 8.5, z, 1.8, 2, 1.8, x === z ? "redFruit" : "amberFruit");
      }, 3);
      corners((x, z) => box(x, 4, z, 0.7, 10, 0.7, "cream"), 6.5);
      square(4, 13, 10, "glass");
      for (let j of [-6.5, 0, 6.5]) {
        box(8, 14, 8 + j, 13.6, 0.6, 0.6, "cream");
        box(8 + j, 14, 8, 0.6, 0.6, 13, "cream");
      }
      break;
    case 7:
    case 13: {
      let n = i === 7 ? "green" : "amber";
      chassis(6, "seal" + n, "iron", "gold");
      square(6, 10, 0.7, n + "Gem");
      ring(6, 6, "iron", 2, 1.4);
      box(8, 7, 13, 2, 7, 2, "iron");
      box(8, 13, 10, 2, 2, 8, "iron");
      box(8, 11, 7, 2, 3, 2, "goldBolt");
      box(8, 6.7, 7, 0.8, 4.3, 0.8, n + "Gem");
      for (let j of signs) box(8 + j * 3, 6.4, 8 + j, 1, 1, 1, n + "Fruit");
      break;
    }
    case 14:
      chassis(6, "boards", "iron");
      box(8, 6, 12, 13, 8, 2, "sproutgreen");
      for (let j of signs) box(8 + j * 5.7, 6, 12, 1.6, 8.5, 2.5, "iron");
      box(8, 6, 5, 11, 1.6, 6, "oak", -22.5, "x", "boards");
      for (let j = 0; j < 4; j++)
        box(5 + j * 2, 7.4, 5, 1.7, 1, 2, j ? "leaf" : "gold", -22.5, "x");
  }
  const id = "machine_" + i;
  place(id);
  const variants = { "tier=1": { model: "starling:block/" + id } },
    overrides = [];
  for (let tier = 2; tier <= 5; tier++) {
    const name = id + "_tier_" + tier;
    const target = "starling:block/" + name;
    // Successive fittings remain on the casing when the next tier is added.
    if (tier === 2) ring(0.05, 7.53, "gold", 0.8, 1.35);
    if (tier === 3)
      corners((x, z) => {
        box(x, 1, z, 1.3, 9, 1.3, "iron");
        box(x, 9.5, z, 1.6, 1.8, 1.6, "goldBolt");
      }, 7.15);
    if (tier === 4) {
      ring(10, 7.2, "gold", 1, 1);
      corners((x, z) => jewel(x, 11.3, z, 1.55, 3.3, "aqua"), 7.15);
    }
    if (tier === 5)
      for (let side of signs) {
        box(8 + side * 7.35, 2.1, 8, 1.15, 7, 7, "seallilac");
        box(8 + side * 7.35, 4, 8, 1.3, 3, 3, "lilacGem", 45, "x");
        box(8, 10.6, 8 + side * 7.3, 3, 3, 1.3, "gold", 45);
        box(8, 11, 8 + side * 7.5, 2, 2, 1.4, "lilacGem", 45);
      }
    write("models/block/" + name, m);
    variants["tier=" + tier] = { model: target };
    overrides.push({
      predicate: { "starling:tier": (tier - 1) / 4 },
      model: target,
    });
  }
  write("blockstates/" + id, { variants });
  write("models/item/" + id, { parent: "starling:block/" + id, overrides });
}
function link(id, path = id) {
  write("models/item/" + id, { parent: "starling:block/" + path });
}
function place(id) {
  write("models/block/" + id, m);
  link(id);
}
for (let i = 0; i < 16; i++) machine(i);
const plants = fs
  .readFileSync("src/main/resources/syl_items.txt", "utf8")
  .trim()
  .split(/\s+/);
const products = [
  ...plants.slice(5, 15),
  ...plants.slice(41, 49),
  ...plants.slice(59),
];
function flower(x, y, z, petal, s = 1) {
  for (let j of signs) {
    box(x + 2 * s, y, z + j * 1.1 * s, 1.8 * s, 3 * s, 2 * s, petal, -45);
    box(x - 2 * s, y, z + j * 1.1 * s, 1.8 * s, 3 * s, 2 * s, petal, 45);
    box(x, y, z + 2 * s, 2.4 * s, 3 * s, 1.9 * s, petal, 45 * j, "x");
  }
  box(x, y + s, z, 2.6 * s, 1.7 * s, 2.6 * s, "amberGem");
}
function plant(i, age) {
  m = model();
  m.display.gui = transform([18, 203, 0], 0.76);
  if (i < products.length) {
    square(-1, 14, 1.5, "soil");
    ring(-0.9, 6.6, "oak", 1, 1.35);
  }
  if (i === 0 || i >= products.length) {
    let grain =
      i === products.length + 2
        ? "cream"
        : i === products.length
        ? "amber"
        : "gold";
    for (let a of [-1, 0, 1])
      for (let b of [-1, 0, 1]) {
        let x = 8 + 4.4 * a,
          z = 8 + 4.3 * b,
          h = 3 + age * 2.35 + Math.sin(2 * a + b) * 1.6;
        box(x, -0.5, z, 1.1, h, 1.1, age < 3 ? "leaf" : "gold");
        box(
          x + 0.88,
          h * 0.24,
          z,
          1,
          h * 0.67,
          1.6,
          age < 3 ? "frond" : "amber",
          -22.5
        );
        if (age >= 2) {
          let size = i === products.length ? 3 : 2;
          box(x, h - 1, z, size, 4, size, age === 2 ? "leaf" : grain);
          for (let j of signs)
            box(x + size * 0.5 * j, h - 0.8, z, 1, 2.7, 1.4, grain, -22.5 * j);
          box(x, h + 3, z, 1, 1.4, 1, grain);
        }
      }
    return;
  }
  if (age === 0) {
    sprig(8, 0.4, 8, 0.95);
    return;
  }
  if (age === 1) {
    sprig(8, 0.4, 8, 1.5);
    box(8, 6, 8, 2.4, 1.9, 2.4, "moss");
    return;
  }
  let scale = age === 2 ? 0.75 : 1;
  for (let j of signs)
    for (let k of signs) {
      if (![4, 6].includes(i))
        box(8 + j * 3, 0.7, 8 + k * 2, 3.2, 3.7, 3, "frond", -45 * j);
    }
  box(8, 0, 8, 1.7, 9, 1.7, "leaf");
  if (i === 18) {
    flower(8, 8, 8, "pinkFruit", 1.9);
    flower(8, 10, 8, "amberFruit", 1.2);
    jewel(8, 11, 8, 2, 4, "amber");
  } else if (i === 19) {
    for (let j of signs) {
      box(8 + j * 3, 5, 8, 1, 7, 1, "frond", -45 * j);
      box(8 + j * 4, 7, 8, 5, 5, 6, j > 0 ? "blueFruit" : "redFruit");
      box(8 + j * 4, 12, 8, 4, 1.4, 4, "moss", 22.5 * j);
    }
    box(8, 4, 5, 4, 4, 4, "violetFruit");
  } else if (i === 20) {
    for (let j of [-1, 0, 1]) {
      const x = 8 + j * 4;
      box(x, 6, 8, 1, 6, 1, "violet", j * -22.5);
      box(x, 11, 8, 3, 3, 3, "pearlFruit");
      box(x, 10, 8, 4, 1, 4, "lilac");
      jewel(x, 8, 8, 1.8, 2, "aqua");
    }
    box(8, 12, 8, 11, 1, 2, "violet");
  } else if (i === 21) {
    for (let j of signs)
      for (let k of signs)
        box(
          8 + 3 * j,
          5,
          8 + 3 * k,
          3.5,
          7,
          3.5,
          j * k > 0 ? "amberGem" : "redGem",
          -45 * j
        );
    jewel(8, 6, 8, 4.2, 10, "red");
    flower(8, 6, 5, "amberFruit", 1.2);
  } else if (i === 6 || i === 4) {
    if (i === 6) {
      box(8, 1, 8, 7.6, 6.5, 6, "root", 0, "z", "oak");
      for (let s of signs) {
        box(8 + 4.2 * s, 1, 8, 2, 4, 2, "oak", s * 45);
        box(8 + s * 1.9, 0, 7, 2, 2, 2, "oak", 22.5 * s);
      }
    } else {
      for (let j = 0; j < 4; j++)
        box(
          8,
          j * 2,
          8,
          2 + j * 1.85,
          2.2,
          2 + j * 1.85,
          j === 3 ? "amberFruit" : "amber"
        );
    }
    for (let s of signs) {
      box(8 + s * 2.6, 7.3, 8, 3, 7, 4, "frond", -45 * s);
      box(8, 7.2, 8 + s * 2, 3.3, 7.5, 3, "frond", 22.5 * s, "x");
    }
  } else if ([1, 8, 9, 10, 11, 15, 16].includes(i)) {
    let hue = {
      1: "blue",
      8: "aqua",
      9: "lilac",
      10: "violet",
      11: "red",
      15: "mint",
      16: "pearl",
    }[i];
    if (i === 8) box(8, 0, 8, 2.8, 11, 2.8, "bark");
    for (let s of signs)
      for (let t of signs) {
        let mat = i === 8 ? "blueFruit" : "moss";
        box(8 + s * 3.1, 8.6, 8 + t * 2.7, 6.6, 4.7, 6, mat, 22.5 * s);
        box(
          8 + s * 5.7,
          7,
          8 + t * 2.9,
          2,
          4,
          4,
          i === 8 ? "aquaFruit" : "frond",
          22.5 * s
        );
        if (i === 9 || age < 2) continue;
        let x = 8 + s * 3.8,
          z = 8 + t * 5.25,
          y = s * t > 0 ? 4.1 : 5.4;
        if (i === 10) {
          for (let j of signs)
            box(x + j * 1.16, y + 1, z, 2.3, 2.4, 2.5, "lilacFruit");
          box(x, y - 0.8, z + 0.4 * t, 2.6, 2.8, 2.8, "violetFruit");
        } else if (i === 16) {
          box(x, y + 0.8, z, 2.8, 3.2, 2.8, "pearlFruit");
          box(x, y, z, 4, 1.6, 4, "pearlFruit");
          box(x, y - 0.9, z, 1, 1, 1, "amber");
        } else box(x, y, z, 4.3, 4.5, 4.3, hue + (i === 15 ? "Gem" : "Fruit"));
      }
    square(11, 7.8, 3.1, i === 8 ? "blueFruit" : "moss");
    if (i === 9) box(8, 2.5, 8, 7.3, 6.4, 11, "lilacFruit");
  } else if (i === 3) {
    for (let j of [-1, 0, 1]) {
      let x = 8 + 5 * j,
        z = j === 0 ? 9.5 : 5.8,
        h = j === 0 ? 10 : 4.7,
        r = j === 0 ? 10 : 5.2;
      box(x, 0, z, 2.6, h, 2.6, "cream");
      box(x, h, z, r, 2, r, "cap");
      box(x, h + 2, z, r * 0.77, 1.8, r * 0.77, "cap");
      box(x, h + 3.8, z, r * 0.47, 1.1, r * 0.47, "lilacFruit");
    }
  } else if ([2, 5, 7].includes(i)) {
    let mat = ["pearlFruit", "pinkFruit", "blueFruit"][[2, 5, 7].indexOf(i)];
    for (let s of signs) {
      box(8 + 3 * s, 3, 8, 1, 7, 1, "leaf", -22.5 * s);
      flower(8 + 4 * s, 7, 7, mat, i === 5 ? 1.2 : 0.88);
    }
    flower(8, 10, 8, mat, 1.45);
    if (i === 5) flower(8, 7, 4, mat, 1.17);
  } else {
    let n = { 12: "violet", 13: "amber", 14: "red", 17: "lilac" }[i] || "aqua";
    for (let s of signs) {
      for (let j of signs)
        box(8 + 3.8 * s, 5, 8 + j * 2.2, 3, 6, 3, n + "Gem", -45 * s);
      box(
        8 + 3.2 * s,
        4,
        8,
        3.8,
        7,
        3.8,
        i === 17 ? "blueGem" : n + "Gem",
        -22.5 * s
      );
    }
    jewel(8, 5, 8, 4.6, 11, n);
    if (i === 17)
      for (let s of signs) box(8 + 3 * s, 2.5, 4, 2, 2, 2, "sealaqua", 45);
  }
  // Uniform scaling around the foot keeps planted and harvested models in register.
  for (let c of m.elements.slice(5)) {
    for (let v of [c.from, c.to, c.rotation?.origin])
      if (v)
        for (let k = 0; k < 3; k++) {
          let origin = k === 1 ? 0 : 8;
          v[k] = round(origin + (v[k] - origin) * scale);
        }
  }
}
for (let [i, id] of [...products, "corn", "barley", "rice"].entries()) {
  let prefix = i < products.length ? "syl_plant_" + i + "_" : id,
    variants = {};
  for (let stage = 0; stage < 4; stage++) {
    plant(i, stage);
    write("models/block/" + prefix + stage, m);
    variants["age=" + stage] = { model: "starling:block/" + prefix + stage };
  }
  if (i < products.length) write("blockstates/syl_plant_" + i, { variants });
  link(id, prefix + "3");
}
const hues = [
  "green",
  "aqua",
  "lilac",
  "amber",
  "red",
  "pearl",
  "mint",
  "violet",
];
function chest(n) {
  let color = hues[n],
    metal = n === 0 ? "iron" : "gold";
  box(8, 1, 8, 14, 8, 11, color, 0, "z", "boards");
  box(8, 9, 8, 14, 3, 11, color);
  box(8, 12, 8, 14, 1.8, 8, color);
  for (let y of [1, 8, 9]) box(8, y, 8, 14.4, 1, 11.4, metal);
  for (let j of signs) {
    let x = 8 + j * 5.45;
    box(x, 0.8, 8, 1.7, 11, 11.8, metal + "Bolt");
    box(x, 11.8, 8, 1.7, 2.4, 8.6, metal);
    for (let k of signs) box(x, 0, 8 + k * 4.8, 2.3, 2, 2.4, metal + "Bolt");
  }
  box(8, 5.9, 2, 4, 4, 1, metal, 45);
  box(8, 6.6, 1.3, 2.7, 2.7, 0.7, color + "Gem", 45);
}
function decor(i) {
  m = model();
  switch (i) {
    case 0:
      box(8, 2, 8, 12, 2, 16, "boards");
      box(8, 4, 8, 11, 2, 15, "green");
      box(8, 6, 13, 9, 1, 4, "cream");
      for (let j of signs)
        for (let k of signs)
          box(
            8 + j * 5.7,
            0,
            8 + k * 7,
            1.6,
            k === 1 ? 10 : 6,
            1.6,
            "goldBolt"
          );
      box(8, 5, 15, 10, 4, 1, "sproutgreen");
      break;
    case 1:
      corners((x, z) => box(x, 0, z, 2, 8, 2, "oak"));
      square(8, 15, 1, "boards");
      for (let j of signs) {
        box(8 + j * 4, 9, 11, 3, 3.8, 3, j === 1 ? "mintFruit" : "lilacFruit");
        box(8 + j * 4, 12.8, 11, 1.6, 1.5, 1.6, "gold");
      }
      book(8, 10, 5);
      break;
    case 2:
      box(8, 0, 13, 15, 16, 2, "boards");
      for (let j of [1, 15]) box(j, 0, 10, 1.6, 16, 8, "oak");
      for (let y of [0, 5, 10, 15]) {
        box(8, y, 10, 13, 1, 8, "gold");
        if (y < 15)
          for (let x = 0; x < 8; x++)
            box(
              2.6 + 1.53 * x,
              y + 1,
              9,
              1.5,
              3 + (x % 2),
              4,
              hues[(x + y) % 8]
            );
      }
      break;
    case 3:
      box(8, 1, 8, 12, 4, 11, "oak");
      box(8, 5, 8, 11, 2, 11, "violet");
      box(8, 6, 13, 11, 9, 2, "seallilac");
      for (let j of signs) {
        box(8 + j * 5.6, 0, 8, 2, 9, 10, "oak");
        box(8 + j * 5.6, 9, 8, 2.2, 1.3, 10, "gold");
        box(8 + j * 5.6, 9, 13, 2, 7, 2, "goldBolt");
      }
      break;
    case 4:
      square(0, 14, 2, "iron", "aquaGem");
      ring(2, 6, "iron");
      square(2, 3, 6, "sealaqua");
      square(8, 8, 1, "gold", "aquaGem");
      jewel(8, 9, 8, 3, 6, "aqua");
      corners((x, z) => box(x, 2, z, 1, 6, 1, "aquaGem"), 3);
      break;
    case 5:
      square(7, 1.5, 9, "gold");
      ring(9, 5, "gold", 1);
      corners((x, z) => {
        jewel(x, 2, z, 2.5, 6, "lilac");
        box(x, 7, z, 3, 2, 3, "goldBolt");
      }, 5);
      for (let a of [-45, 45]) box(8, 8, 8, 15, 1, 1, "gold", a, "y");
      break;
    case 6:
      chassis(5, "sproutgreen", "oak");
      square(5, 12, 1, "soil");
      for (let j of [-1, 0, 1]) {
        sprig(8 + 4 * j, 6, 8);
        flower(
          8 + 4 * j,
          10,
          8,
          ["pinkFruit", "blueFruit", "pearlFruit"][1 + j],
          0.73
        );
      }
      break;
    case 7:
    case 8:
    case 14:
      square(0, 12, 2, "slate", "gold");
      square(2, 2, 10, "bark");
      box(8, 10, 8, 13, 1.7, 2, "oak");
      if (i === 8) {
        for (let j of signs) {
          box(8 + j * 3, 3, 6, 1.8, 9, 1.4, j === 1 ? "aquaGem" : "iron");
          box(8 + j * 3, 11, 6, 5, 1, 2, "gold");
          box(8 + j * 3, 12, 6, 1.4, 3, 1.4, "oak");
        }
      } else {
        box(8, 6, 8, 7, 6, 4, i === 7 ? "sealaqua" : "sealgreen");
        box(8, 12, 8, 4, 4, 4, i === 7 ? "iron" : "slate");
        for (let j of signs) {
          box(8 + j * 5, 6, 8, 2.6, 6, 3, "iron", j * 22.5);
          box(8 + j * 4, 10, 8, 3.5, 2.5, 5, "goldBolt");
          if (i === 14) box(8 + j * 1.9, 2, 8, 3, 4, 3, "iron");
        }
      }
      break;
    case 9:
      box(8, 1, 8, 14, 14, 2, "gold");
      box(8, 2, 7, 12, 12, 1, "violet");
      box(8, 4, 6, 5, 6, 1, "cream");
      for (let j of signs) {
        box(8 + j * 1.4, 7, 5.4, 0.85, 1.2, 0.6, "green");
        box(8 + j * 3, 4, 6, 1.2, 7, 1.2, "amber");
      }
      for (let j of [-1, 0, 1])
        box(8 + j * 2, 10, 6, 1.8, j ? 2 : 3, 1, "goldBolt");
      box(8, 2, 6, 8, 3, 1.5, "sproutgreen");
      break;
    case 10:
      square(0, 15, 2, "gold");
      square(2, 13, 11, "glass");
      square(13, 15, 2, "oak");
      for (let j of signs) {
        box(
          8 + j * 2,
          7 + j * 2,
          8,
          4,
          2,
          2,
          j === 1 ? "amberFruit" : "pinkFruit"
        );
        box(5 + j * 2, 7 + j * 2, 8, 1.5, 2, 1.5, "gold", 45);
        sprig(8 + j * 4, 2, 6);
      }
      break;
    case 11:
      square(0, 13, 2, "boards");
      ring(2, 5.5, "bark", 3, 2);
      ring(4, 6, "oak", 2, 1);
      jewel(8, 2, 8, 7, 10, "violet");
      square(6, 7.3, 1, "gold");
      break;
    case 12:
      chest(2);
      break;
    case 13:
      square(0, 14, 1.5, "slate");
      box(8, 1, 8, 11, 13, 1, "runelilac");
      for (let j of signs) {
        box(8 + 6 * j, 1, 8, 2, 13, 3, "slate");
        box(8 + 6 * j, 11, 8, 2.4, 3, 3.4, "goldBolt");
      }
      box(8, 14, 8, 14, 2, 3, "gold");
      box(8, 12, 6, 3, 3, 1, "lilacGem", 45);
      break;
  }
  place("syl_decor_" + i);
}
for (let i = 0; i < 15; i++) decor(i);
function item(id) {
  m = model();
  let n = Number(id.split("_").at(-1)),
    h = hues[n];
  if (id.startsWith("crate_")) chest(n);
  else if (id.startsWith("mount_")) {
    square(1, 8, 2, "gold");
    square(3, 10, 5, h + "Fruit");
    square(8, 9, 3, h + "Gem");
    square(11, 7, 2, h);
    square(13, 4, 2, h + "Gem");
    square(6, 10.4, 1.3, "gold");
    for (let j of signs) box(8, 5, 8 + j * 5.25, 3, 3, 0.8, h + "Gem", 45);
  } else if (id.startsWith("rune_") || id === "nature_rune") {
    let symbol =
      [
        "sealgreen",
        "runeaqua",
        "seallilac",
        "sealamber",
        "runelilac",
        "runegreen",
      ][n] || "sproutgreen";
    box(8, 2, 8, 10, 12, 4, "slate");
    box(8, 3, 6, 9, 10, 0.5, symbol);
    for (let j of signs) box(8 + j * 5, 4, 8, 1.6, 8, 4.2, "gold");
    for (let y of [1, 13.4]) box(8, y, 8, 7, 1.6, 4.5, "goldBolt");
  } else if (id === "spell_book") {
    box(8, 1, 8, 11, 14, 4, "paper");
    for (let j of signs) box(8, 1, 8 + j * 2, 12, 14, 0.8, "sproutgreen");
    box(2.5, 1, 8, 2, 14, 5, "oak");
    for (let y of [2, 12]) box(2.5, y, 8, 2.4, 1.3, 5.4, "goldBolt");
    box(13, 7, 8, 2, 2, 5, "goldBolt");
  } else if (id === "syl_whistle") {
    box(8, 6, 8, 12, 4, 4, "oak");
    for (let x of [3, 11]) box(x, 5, 8, 1.4, 6, 6, "gold");
    for (let x of [5, 7, 9]) box(x, 7, 6, 1.4, 1.4, 0.5, "slate");
    box(14, 7, 8, 3, 2, 3, "mint");
  } else if (id === "syl_focus") {
    box(8, 0, 8, 2, 11, 2, "bark");
    square(1, 2.6, 1.5, "gold");
    square(9, 4, 2, "gold");
    jewel(8, 11, 8, 3, 5, "mint");
    for (let j of signs) box(8 + j * 2.7, 9, 8, 1.5, 5, 2, "gold", -j * 22.5);
  } else if (["gear_0", "gear_1", "gear_2", "gear_4"].includes(id)) {
    let mat = ["oak", "blue", "violet", "", "amber"][n];
    box(8, 6, 8, 11, 3, 10, mat);
    for (let j of signs) {
      box(8 + 5 * j, 3, 8, 2, 6, 10, mat);
      box(8 + 5 * j, 2, 8, 2.2, 1.7, 10, "goldBolt");
      box(8 + 5 * j, 9, 8, 2.3, 2.4, 6, n === 1 ? "iron" : "gold");
    }
    box(
      8,
      6,
      3,
      5,
      5,
      1,
      n === 0
        ? "goldBolt"
        : n === 2
        ? "runelilac"
        : n === 1
        ? "sealaqua"
        : "sealamber",
      45
    );
    if (n === 0) box(8, 9, 12, 8, 3, 2, "bark");
  } else {
    let color =
      id === "gear_3" ? "green" : id === "mana_crystal" ? "aqua" : "lilac";
    jewel(8, 1, 8, 7, 14, color);
    for (let j of signs)
      box(8 + 4 * j, 2, 8, 3, 7, 3, color + "Gem", -j * 22.5);
    if (id === "catalyst") ring(4, 5, "gold");
  }
  m.display.gui = transform([18, 206, 0], 0.78);
  write("models/item/" + id, m);
}
for (let id of [
  ...plants.slice(0, 5),
  ...plants.slice(15, 35),
  ...hues.map((_, i) => "crate_" + i),
])
  item(id);
// Reuse the original face paintings. Frames and fittings now belong to the same
// mesh in inventory, on the ground, and in the world.
for (let id of list("blockstates")) {
  if (/^(syl_|machine_|corn$|rice$|barley$)/.test(id)) continue;
  if (id === "windmill") {
    m = read("models/block/windmill");
    m.display = { gui: transform([22, 212, 0], 0.73), ...heldBlock };
    // Bevel the edges of the original controller using its existing icon UVs.
    m.elements = m.elements.filter((c) => c.name !== "stud");
    for (let x of [2.4, 13.6])
      for (let z of [2.4, 13.6])
        for (let y of [1.2, 11.8]) {
          let stud = box(x, y, z, 1.8, 1.5, 1.8, "#icon");
          stud.name = "stud";
          for (let face of Object.values(stud.faces))
            face.uv = [13.75, 8.4375, 14.1875, 9.25];
        }
    place(id);
    continue;
  }
  m = model();
  let top = fs.existsSync(root + "textures/block/" + id + "_top.png");
  m.textures.side = "starling:block/" + id;
  if (top) m.textures.top = m.textures.side + "_top";
  m.textures.particle = "#side";
  let base = box(8, 0, 8, 16, 16, 16, "#side", 0, "z", top ? "#top" : "#side");
  for (let face of sides) base.faces[face].cullface = face;
  let isLucky = id.startsWith("lucky_"),
    isOre = id.endsWith("_ore");
  let rim = isOre
    ? "slate"
    : /ice|snow|aurora|flake/.test(id)
    ? "iron"
    : "gold";
  if (isOre) {
    let color = {
      glacium: "aqua",
      void: "violet",
      saphrine: "blue",
      luminite: "amber",
      polar: "red",
      aetherite: "mint",
    }[id.split("_")[0]];
    for (let j of signs)
      for (let [x, y, w] of [
        [5, 5, 3],
        [8, 9, 2],
        [11, 7, 1.6],
      ]) {
        box(x, y, 8 + j * 7.9, w, w, 0.48, color + "Gem", 45);
        box(8 + j * 7.9, y, x, 0.48, w, w, color + "Gem", 45, "x");
        box(x, 7.77 + j * 7.9, y, w, 0.48, w, color + "Gem", 45, "y");
      }
  } else {
    for (let y of [-0.13, 13.93])
      corners((x, z) => box(x, y, z, 2.2, 2.2, 2.2, rim + "Bolt"), 7.05);
    if (!isLucky) {
      ring(0.45, 7.8, rim, 0.61, 0.8);
      ring(14.75, 7.8, rim, 0.61, 0.8);
    }
    if (id.endsWith("_chest")) box(8, 6, 0.1, 3.8, 4, 1.2, "goldBolt");
  }
  place(id);
}
// Sculpt a double-sided relief from each standalone sprite. The distance from
// the transparent edge controls depth. Merge equal-height runs into rectangles.
function relief(id, texture) {
  const png = PNG.sync.read(
    fs.readFileSync(root + "textures/item/" + id + ".png")
  );
  const tool =
    /sword|pick|axe|hoe|bow|shovel|hammer|staff|dagger|scythe|cane|lance|trident|blunderbuss|rod|santa_key/.test(
      id
    );
  const roundItem =
    /egg|orb|fruit|potion|apple|bottle|oil|soup|bag|elixir|flour|powder|serum|backpack/.test(
      id
    );
  const N = 32,
    unit = 16 / N;
  let points = [];
  for (let y = 0; y < N; y++) {
    let row = [];
    for (let x = 0; x < N; x++) {
      let opacity = 0;
      for (let j = 0; j < 4; j++)
        for (let k = 0; k < 4; k++) {
          let u = Math.floor(((x + (k + 0.5) / 4) * png.width) / N),
            v = Math.floor(((y + (j + 0.5) / 4) * png.height) / N);
          opacity += png.data[4 * (u + v * png.width) + 3];
        }
      row.push(opacity > 610);
    }
    points.push(row);
  }
  const grid = points.map((row, y) =>
    row.map((on, x) => {
      if (!on) return 0;
      let depth = 0;
      for (let step of roundItem
        ? [1, 2, 4, 7, 10]
        : tool
        ? [1, 3]
        : [1, 3, 6]) {
        if (
          !points[y - step]?.[x] ||
          !points[y + step]?.[x] ||
          !row[x - step] ||
          !row[x + step]
        )
          break;
        depth++;
      }
      return (
        roundItem
          ? [1.6, 3, 4.2, 5.3, 6.3, 7]
          : tool
          ? [0.8, 1.25, 1.75]
          : [1.1, 1.8, 2.6, 3.2]
      )[depth];
    })
  );
  m = model();
  m.textures = { ink: texture, particle: "#ink" };
  m.gui_light = "front";
  m.display.gui = transform([9, -18, 0], 0.93);
  m.display.fixed = transform([0, 180, 0], 0.94);
  for (let hand of ["right", "left"]) {
    let s = hand === "right" ? 1 : -1;
    m.display["firstperson_" + hand + "hand"] = transform(
      tool ? [0, -90 * s, 25] : [0, -54 * s, 10],
      0.67,
      [1, 3, 1]
    );
    m.display["thirdperson_" + hand + "hand"] = transform(
      tool ? [0, -90 * s, 55] : [0, 0, 0],
      0.67,
      tool ? [0, 4, 0.5] : [0, 3, 1]
    );
  }
  for (let y = 0; y < N; y++)
    for (let x = 0; x < N; x++) {
      let depth = grid[y][x];
      if (!depth) continue;
      let w = 1,
        h = 1;
      while (grid[y][x + w] === depth) w++;
      while (y + h < N && grid[y + h].slice(x, x + w).every((v) => v === depth))
        h++;
      for (let j = y; j < y + h; j++) grid[j].fill(0, x, x + w);
      let a = x * unit,
        b = y * unit,
        c = (x + w) * unit,
        d = (y + h) * unit;
      let cube = box((a + c) / 2, 16 - d, 8, w * unit, h * unit, depth, "#ink");
      let f = cube.faces;
      f.south.uv = [a, b, c, d];
      f.north.uv = [c, b, a, d];
      f.up.uv = [a, b, c, b + unit];
      f.down.uv = [a, d - unit, c, d];
      f.west.uv = [a, b, a + unit, d];
      f.east.uv = [c - unit, b, c, d];
    }
  if (!m.elements.length) throw Error(id);
  write("models/item/" + id, m);
}
for (let id of list("models/item")) {
  let model = read("models/item/" + id);
  let texture = model.textures?.layer0 || model.textures?.ink;
  if (texture) relief(id, texture);
}
// Small seasonal sprites need their own silhouettes, especially in the hand.
for (const id of [
  "santa_hat",
  "santa_coat",
  "xmas_gift",
  "astral_cane",
  "candy_cane",
  "sea_shell",
  "luck_charm",
  "luck_elixir",
  "luck_fragment",
  "berry_bite",
]) {
  m = model();
  m.display.gui = transform([18, 203, 0], 0.78);
  switch (id) {
    case "santa_hat":
      square(1, 13, 3, "pearlFruit");
      square(4, 11, 4, "redFruit");
      box(7, 8, 8, 8, 3, 8, "red", 22.5);
      box(4.5, 10, 8, 5, 3, 5, "red", -22.5);
      box(2, 8, 8, 3.8, 3.8, 3.8, "pearlFruit");
      box(10, 2, 1.3, 2.4, 2.4, 1, "sproutgreen", 45);
      break;
    case "santa_coat":
      box(8, 2, 8, 8, 11, 5, "red");
      box(8, 1, 8, 8.5, 2, 5.5, "pearlFruit");
      box(8, 3, 8, 1.5, 10, 5.6, "pearlFruit");
      box(8, 5, 8, 8.4, 2, 6, "bark");
      box(8, 4.6, 5, 3.1, 2.8, 0.9, "goldBolt");
      for (let j of signs) {
        box(8 + j * 5.4, 6, 8, 3, 7, 5, "redFruit", 22.5 * j);
        box(8 + j * 6.7, 4.7, 8, 3.5, 2, 5.4, "pearlFruit", 22.5 * j);
        box(8 + j * 2, 11, 7, 4.7, 2, 5, "pearlFruit", 22.5 * j);
      }
      break;
    case "xmas_gift":
      square(1, 11, 8, "redFruit");
      square(9, 12, 2.5, "red");
      for (let j of signs) {
        box(8 + j * 2, 11.8, 8, 4, 2, 2, "gold", 22.5 * j);
        box(8 + j * 5.75, 1, 8, 1, 10.6, 2, "gold");
        box(8, 1, 8 + j * 5.75, 2, 10.6, 1, "gold");
      }
      box(8, 11.5, 8, 2, 0.4, 12, "gold");
      box(8, 11.5, 8, 12, 0.4, 2, "gold");
      square(12, 2.4, 2, "greenGem");
      break;
    case "astral_cane":
    case "candy_cane": {
      let astral = id === "astral_cane";
      for (let i = 0; i < 7; i++)
        square(
          0.2 + i * 1.95,
          2.3,
          1.95,
          i % 2 ? "pearlFruit" : astral ? "violet" : "red"
        );
      box(6.6, 13, 8, 3.7, 2, 2.3, astral ? "gold" : "pearlFruit", 22.5);
      box(4, 13, 8, 3, 2, 2.3, astral ? "lilacGem" : "red", -22.5);
      box(3, 10.7, 8, 2.3, 3, 2.3, astral ? "gold" : "pearlFruit");
      box(6, 8.7, 8, 2.1, 2.1, 2.6, astral ? "aquaGem" : "sproutgreen", 45);
      m.display.gui = transform([7, 195, -27], 0.93, [1, 0, 0]);
      break;
    }
    case "sea_shell":
      for (let i = -2; i <= 2; i++) {
        box(
          8 + 2.25 * i,
          3,
          8,
          2.4,
          10 - Math.abs(i),
          5 - Math.abs(i),
          "pinkFruit",
          -22.5 * i
        );
      }
      box(8, 2, 8, 6, 2, 4, "gold");
      box(8, 4, 5, 4, 4, 4, "pearlFruit");
      break;
    case "luck_charm":
      square(1, 2, 5, "gold");
      for (let j of signs)
        for (let k of signs)
          box(8 + j * 2.9, 6 + k * 2.6, 8, 5, 5, 3, "greenFruit", 45);
      box(8, 7.2, 6, 3, 3, 2, "goldBolt", 45);
      break;
    case "luck_elixir":
      square(1, 6, 1, "gold");
      square(2, 8, 6, "mintFruit");
      square(8, 6, 1.5, "mintGem");
      square(9.5, 3, 2, "greenGem");
      square(11.5, 5, 1.2, "goldBolt");
      square(12.7, 3, 2, "oak");
      box(8, 3, 4, 4, 4, 1, "sproutgreen", 45);
      break;
    case "luck_fragment":
      jewel(8, 2, 8, 6, 12, "mint");
      box(8, 1, 8, 5, 5, 5, "greenGem", 45);
      ring(6, 3.2, "gold", 0.9, 0.8);
      break;
    case "berry_bite":
      square(2, 8, 8, "redFruit");
      square(3, 10, 6, "pinkFruit");
      square(10, 1.6, 3, "oak");
      box(6, 11, 8, 4.6, 2, 3, "frond", -22.5);
      box(10, 10, 8, 5, 2, 3, "frond", 22.5);
      break;
  }
  write("models/item/" + id, m);
}
