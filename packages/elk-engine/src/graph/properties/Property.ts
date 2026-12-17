// SPDX-License-Identifier: EPL-2.0
import type { Comparable } from '../../java/lang/Comparable.js';
import { IllegalStateException } from '../../java/lang/IllegalStateException.js';
import * as JavaString from '../../java/lang/JavaString.js';
import { ElkReflect } from '../util/ElkReflect.js';
import type { IProperty } from './IProperty.js';

/**
 * Type guard for the JVM bridge cast to `IProperty` in the two `PropertyKeyValueConverter`s'
 * `checkCast` (TypeScript interfaces vanish at run time): an object with a `getId` function, so a
 * consumer's structurally typed `IProperty` key still converts. The `instanceof IProperty<?>` test
 * of an `equals` body uses the brand, {@link isIPropertyInstance} (issue #191).
 *
 * @see org.eclipse.elk.graph.text/src/org/eclipse/elk/graph/text/conversion/PropertyKeyValueConverter.xtend
 * @see org.eclipse.elk.graph.json.text/src/org/eclipse/elk/graph/json/text/conversion/PropertyKeyValueConverter.xtend
 */
export function isIProperty(o: unknown): o is IProperty<unknown> {
  return typeof o === 'object' && o !== null && 'getId' in o && typeof o.getId === 'function';
}

/**
 * The run-time brand of the Java implementers of `IProperty` ({@link Property} and
 * `LayoutOptionData`), which declare it as a field; a subclass inherits it, as a Java subclass
 * inherits `implements`. A unique symbol, not `Symbol.for`, so the global registry cannot forge
 * it; it is exported inside the package only (not from `src/index.ts`), so a consumer cannot set it.
 */
// Code review: the brand is a per-module-instance symbol, so a Property from a second loaded copy of this package is
// not `equals` to one from this copy (the symbol is package-internal, not module-local: LayoutOptionData imports it).
// Revisit if the package can be loaded twice in one realm (duplicate bundles, a dual ESM/CJS install) or if a
// consumer needs cross-copy property equality.
export const IPROPERTY_BRAND: unique symbol = Symbol('IProperty');

/**
 * Java `o instanceof IProperty<?>` in an `equals` body: true only for an object that carries
 * {@link IPROPERTY_BRAND} (translation-rules §6.10, issue #191).
 *
 * @see org.eclipse.elk.graph/src/org/eclipse/elk/graph/properties/Property.java
 */
export function isIPropertyInstance(o: unknown): o is IProperty<unknown> {
  // Code review: `isIPropertyInstance` trusts the brand alone, so a spread copy or `Object.create` clone of a Property
  // passes the guard but has no `getId`, and `equals` then throws a TypeError where Java `instanceof` returns false.
  // Revisit if Property or LayoutOptionData instances are ever cloned by spread or `Object.create`, or if the brand
  // leaves the package.
  return typeof o === 'object' && o !== null && (o as { [IPROPERTY_BRAND]?: unknown })[IPROPERTY_BRAND] === true;
}

/**
 * Definition of a property that can be set on an {@link IPropertyHolder}. A property is described
 * by its identifier, which is a String. Properties may have a default value which is returned by
 * a property holder if the property is not set on it. Properties may also define lower and upper
 * bounds that restrict which values are considered legal.
 *
 * The five Java constructors are one constructor with optional parameters, except
 * `Property(IProperty<T> other, T defaultValue)`, which clashes by arity with
 * `Property(String id, T defaultValue)` at run time and is {@link Property.withDefault}.
 *
 * @param <T> type of the property
 * @author msp
 * @see org.eclipse.elk.graph/src/org/eclipse/elk/graph/properties/Property.java
 */
export class Property<T> implements IProperty<T>, Comparable<IProperty<unknown>> {
  // Declared before the instance fields (Java declares them last): TypeScript rejects a field
  // initializer that reads a static declared later.
  /** the default lower bound, which is smaller than everything else. */
  static readonly NEGATIVE_INFINITY: Comparable<unknown> & { toString(): string } = {
    compareTo: (_other: unknown): number => -1,
    toString: (): string => '-∞',
  };

  /** the default upper bound, which is greater than everything else. */
  static readonly POSITIVE_INFINITY: Comparable<unknown> & { toString(): string } = {
    compareTo: (_other: unknown): number => 1,
    toString: (): string => '+∞',
  };

  /**
   * Java `implements IProperty<T>`, tested by {@link isIPropertyInstance}.
   *
   * @internal
   */
  readonly [IPROPERTY_BRAND] = true as const;

  /** identifier of this property. */
  private readonly id: string;
  /** the default value of this property. */
  private defaultValue: T;
  /** the lower bound of this property. */
  private lowerBound: Comparable<T> = Property.NEGATIVE_INFINITY;
  /** the upper bound of this property. */
  private upperBound: Comparable<T> = Property.POSITIVE_INFINITY;

  /**
   * Creates a property with given identifier, default value, and lower and upper bound. Covers the
   * Java constructors `Property(id)` (default value `null`), `Property(id, defaultValue)`,
   * `Property(id, defaultValue, lowerBound)` and `Property(id, defaultValue, lowerBound, upperBound)`.
   *
   * @param id the identifier
   * @param defaultValue the default value, `null` if omitted
   * @param lowerBound the lower bound, or `null` if the default lower bound shall be taken
   * @param upperBound the upper bound, or `null` if the default upper bound shall be taken
   */
  constructor(id: string, defaultValue?: T, lowerBound?: Comparable<T> | null, upperBound?: Comparable<T> | null) {
    this.id = id;
    this.defaultValue = (defaultValue ?? null) as T;
    if (lowerBound !== undefined && lowerBound !== null) {
      this.lowerBound = lowerBound;
    }
    if (upperBound !== undefined && upperBound !== null) {
      this.upperBound = upperBound;
    }
  }

  /**
   * Creates a property using another property as identifier, but changing the default value
   * (Java constructor `Property(IProperty<T> other, T defaultValue)`).
   *
   * @param other another property
   * @param defaultValue the new default value
   */
  static withDefault<T>(other: IProperty<T>, defaultValue: T): Property<T> {
    return new Property<T>(other.getId(), defaultValue);
  }

  /**
   * Java `obj instanceof IProperty<?>` and the same id. Nominal in this port: true only for a `Property`, a
   * `LayoutOptionData` or a subclass of either; a structurally typed `IProperty` object is never equal (ruling on
   * issue #191). Subclass `Property` for a key that must equal one.
   */
  equals(obj: unknown): boolean {
    if (isIPropertyInstance(obj)) {
      return this.id === obj.getId();
    } else {
      return false;
    }
  }

  hashCode(): number {
    return JavaString.hashCode(this.id);
  }

  toString(): string {
    return this.id;
  }

  /**
   * Returns the default value of this property.
   *
   * @return the default value.
   */
  getDefault(): T {
    // Clone the default value if it's a Cloneable. One would have to use reflection for this to work
    // properly (classes implementing Cloneable are not required to make their clone() method
    // public, so we need to check if they have such a method and invoke it via reflection, which
    // results in ugly and unchecked type casting)
    // HOWEVER, since GWT doesn't support reflection, a helper class is used that is able to clone
    // those objects that are viable as property values
    if (ElkReflect.isCloneable(this.defaultValue)) {
      const clone = ElkReflect.clone(this.defaultValue);
      if (clone === null) {
        throw new IllegalStateException(
          `Couldn't clone property '${this.id}'. ` +
            'Make sure its type is registered with the ElkReflect utility class.',
        );
      }
      return clone;
    } else {
      return this.defaultValue;
    }
  }

  getId(): string {
    return this.id;
  }

  getLowerBound(): Comparable<T> {
    return this.lowerBound;
  }

  getUpperBound(): Comparable<T> {
    return this.upperBound;
  }

  compareTo(other: IProperty<unknown>): number {
    return JavaString.compareTo(this.id, other.getId());
  }
}
