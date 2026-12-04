// Same formulas as android/app/src/main/java/com/daryapolymer/sc/Calc.kt — keep them in sync.

/** cm per unit */
export const THICKNESS_UNITS = { 'µm': 1e-4, mm: 0.1 };
export const SIZE_UNITS = { mm: 0.1, cm: 1, m: 100 };

/** density in g/cm³ */
export const DEFAULT_MATERIALS = [
  { id: 1, name: 'نایلکس (HDPE)', density: 0.95 },
  { id: 2, name: 'نایلون (PA)', density: 1.15 },
  { id: 3, name: 'پلی‌اتیلن سبک (LDPE)', density: 0.92 },
  { id: 4, name: 'پلی‌پروپیلن (PP)', density: 0.9 },
  { id: 5, name: 'پت (PET)', density: 1.38 },
  { id: 6, name: 'پی‌وی‌سی (PVC)', density: 1.4 },
];

/** Accepts Persian/Arabic digits and `,` or `٫` as decimal separator. null for blank or invalid. */
export function parseNumber(text) {
  const s = String(text ?? '').trim()
    .replace(/[۰-۹]/g, (d) => String(d.charCodeAt(0) - 0x6f0))
    .replace(/[٠-٩]/g, (d) => String(d.charCodeAt(0) - 0x660))
    .replace(/[,٫]/g, '.');
  return /^(\d*\.?\d+|\d+\.)$/.test(s) ? Number(s) : null;
}

/** Returns null unless density and every dimension are positive. */
export function calculate({ density, thickness, tUnit, length, width, sUnit, quantity }) {
  const t = thickness * THICKNESS_UNITS[tUnit];
  const l = length * SIZE_UNITS[sUnit];
  const w = width * SIZE_UNITS[sUnit];
  if (!(density > 0 && t > 0 && l > 0 && w > 0)) return null;
  const grams = l * w * t * density;
  return {
    sheetGrams: grams,
    sheetsPerKg: 1000 / grams,
    gsm: t * density * 10_000, // 1 m² = 10 000 cm²
    totalKg: quantity > 0 ? (quantity * grams) / 1000 : null,
  };
}

export const fmt = (v, decimals = 2) => v.toLocaleString('en-US', { maximumFractionDigits: decimals });
