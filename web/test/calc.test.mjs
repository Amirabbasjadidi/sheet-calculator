// Run: node web/test/calc.test.mjs
import assert from 'node:assert/strict';
import { calculate, parseNumber, fmt } from '../calc.js';

const close = (a, b) => assert.ok(Math.abs(a - b) < 1e-9, `${a} != ${b}`);

// 100 cm × 50 cm × 0.05 mm HDPE (0.95) = 23.75 g
const r = calculate({ density: 0.95, thickness: 0.05, tUnit: 'mm', length: 100, width: 50, sUnit: 'cm', quantity: 1000 });
close(r.sheetGrams, 23.75);
close(r.sheetsPerKg, 1000 / 23.75);
close(r.gsm, 47.5);
close(r.totalKg, 23.75);

const a = calculate({ density: 1.15, thickness: 50, tUnit: 'µm', length: 1, width: 0.5, sUnit: 'm' });
const b = calculate({ density: 1.15, thickness: 0.05, tUnit: 'mm', length: 1000, width: 500, sUnit: 'mm' });
close(a.sheetGrams, b.sheetGrams);
assert.equal(a.totalKg, null);

assert.equal(calculate({ density: 0.95, thickness: 0, tUnit: 'mm', length: 1, width: 1, sUnit: 'cm' }), null);

assert.equal(parseNumber('۱۲٫۵'), 12.5);
assert.equal(parseNumber(' 12,5 '), 12.5);
assert.equal(parseNumber('.5'), 0.5);
assert.equal(parseNumber(''), null);
assert.equal(parseNumber('NaN'), null);
assert.equal(parseNumber('1e9'), null);
assert.equal(parseNumber('1.2.3'), null);

assert.equal(fmt(1234.5), '1,234.5');
assert.equal(fmt(42), '42');

console.log('calc tests passed');
