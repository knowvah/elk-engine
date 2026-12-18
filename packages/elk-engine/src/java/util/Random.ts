// SPDX-License-Identifier: EPL-2.0
import { log } from '../lang/JavaMath.js';

// BigInt(hex), not a hex bigint literal: GitHub Code Quality reads `0x...n` operands as undefined.
/** Multiplier of the 48-bit linear congruential generator. */
const MULTIPLIER = BigInt(0x5deece66d);
/** Addend of the 48-bit linear congruential generator. */
const ADDEND = BigInt(0xb);
/** Number of state bits. */
const STATE_BITS = 48n;
/** Mask retaining the low 48 bits. */
const MASK = (1n << STATE_BITS) - 1n;
const INT_BITS = 32;
const LONG_BITS = 64n;
const INT_MAX_PLUS_ONE = 2 ** 31;
const TWO_POW_24 = 2 ** 24;
const TWO_POW_27 = 2 ** 27;
/** 2^-53, the scale of a 53-bit random mantissa. */
const DOUBLE_UNIT = 2 ** -53;
const SEED_SPACE = 2 ** 48;

/**
 * Port of `java.util.Random`: a 48-bit linear congruential generator.
 *
 * @see https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Random.html
 */
export class Random {
  // State is a bigint: the 48-bit * 35-bit product (83 bits) exceeds the exact
  // range of a double, and bigint keeps the arithmetic obviously exact. Split
  // 24/24-bit number math would be faster but is harder to verify.
  #seed = 0n;
  #nextNextGaussian = 0;
  #haveNextNextGaussian = false;

  /**
   * A generator seeded with `seed`, or with a nondeterministic seed when it is absent.
   *
   * @throws RangeError for a `number` seed that is not a safe integer, as {@link setSeed}
   */
  constructor(seed?: bigint | number) {
    // Intentional nondeterministic divergence: Java derives the default seed
    // from nanoTime; Math.random() is the browser-safe equivalent. ELK treats
    // randomSeed = 0 the same way (nondeterministic).
    this.setSeed(seed ?? Math.floor(Math.random() * SEED_SPACE));
  }

  /**
   * Resets the generator and discards any cached Gaussian.
   *
   * @throws RangeError for a `number` seed that is not a safe integer. Java's seed is a `long`, which cannot hold a
   *     fraction, NaN or an infinity: pass an integer. It does hold a magnitude above 2^53 - 1, which a `number` does
   *     not hold exactly: pass a `bigint`. ELK's own `randomSeed` option is an `Integer`.
   */
  setSeed(seed: bigint | number): void {
    let big: bigint;
    if (typeof seed === 'bigint') {
      big = seed;
    } else if (Number.isSafeInteger(seed)) {
      big = BigInt(seed);
    } else {
      throw new RangeError(`Random seed ${seed} is not a safe integer`);
    }
    this.#seed = (big ^ MULTIPLIER) & MASK;
    this.#haveNextNextGaussian = false;
  }

  #next(bits: number): number {
    this.#seed = (this.#seed * MULTIPLIER + ADDEND) & MASK;
    return Number(BigInt.asIntN(INT_BITS, this.#seed >> (STATE_BITS - BigInt(bits))));
  }

  /**
   * Next uniform int, or an int in `[0, bound)` when `bound` is given.
   *
   * @throws RangeError for a `bound` that is not an integer in `1..2^31 - 1`. Java throws `IllegalArgumentException` for
   *     `bound <= 0` (the port keeps `RangeError`: ruling of issue #193) and cannot hold the other values. Pass the size
   *     of a range that is not empty.
   */
  nextInt(bound?: number): number {
    if (bound === undefined) return this.#next(INT_BITS);
    if (!Number.isInteger(bound) || bound <= 0 || bound >= INT_MAX_PLUS_ONE) {
      throw new RangeError(`bound must be a positive 32-bit integer: ${bound}`);
    }
    if ((bound & -bound) === bound) {
      return Number((BigInt(bound) * BigInt(this.#next(31))) >> 31n);
    }
    let bits: number;
    let val: number;
    do {
      bits = this.#next(31);
      val = bits % bound;
    } while (bits - val + (bound - 1) >= INT_MAX_PLUS_ONE);
    return val;
  }

  nextLong(): bigint {
    const high = BigInt(this.#next(INT_BITS)) << 32n;
    return BigInt.asIntN(Number(LONG_BITS), high + BigInt(this.#next(INT_BITS)));
  }

  nextDouble(): number {
    return (this.#next(26) * TWO_POW_27 + this.#next(27)) * DOUBLE_UNIT;
  }

  nextFloat(): number {
    return this.#next(24) / TWO_POW_24;
  }

  nextBoolean(): boolean {
    return this.#next(1) !== 0;
  }

  nextGaussian(): number {
    if (this.#haveNextNextGaussian) {
      this.#haveNextNextGaussian = false;
      return this.#nextNextGaussian;
    }
    let v1: number;
    let v2: number;
    let s: number;
    do {
      v1 = 2 * this.nextDouble() - 1;
      v2 = 2 * this.nextDouble() - 1;
      s = v1 * v1 + v2 * v2;
    } while (s >= 1 || s === 0);
    const multiplier = Math.sqrt((-2 * log(s)) / s);
    this.#nextNextGaussian = v2 * multiplier;
    this.#haveNextNextGaussian = true;
    return v1 * multiplier;
  }
}
