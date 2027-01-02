global.window = global;
require("../JavaScript/india-atlas-data.js");
const regions = global.INDIA_ATLAS_REGIONS || {};
const entries = Object.entries(regions);
const expected = 36;
const errors = [];
if (entries.length !== expected) errors.push("Expected 36 states/UTs, found " + entries.length);
const names = [];
for (const [region, packed] of entries) {
  const places = packed.split("|").map(x => x.trim()).filter(Boolean);
  if (places.length < 15 || places.length > 20) errors.push(region + " has " + places.length + " places (expected 15–20)");
  for (const place of places) names.push(place.toLowerCase());
}
if (names.length !== 540) errors.push("Expected 540 destination entries, found " + names.length);
const duplicates = names.filter((name, i) => names.indexOf(name) !== i);
if (duplicates.length) errors.push("Duplicate destinations: " + [...new Set(duplicates)].join(", "));
if (errors.length) { console.error(errors.join("\n")); process.exit(1); }
console.log("India atlas validated: " + entries.length + " regions, " + names.length + " unique destinations.");
