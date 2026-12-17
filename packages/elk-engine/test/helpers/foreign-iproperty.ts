// SPDX-License-Identifier: EPL-2.0
import type { IProperty } from '../../src/graph/properties/IProperty.js';
import { Property } from '../../src/graph/properties/Property.js';

/**
 * A plain object with the four `IProperty` methods and no brand: a consumer's structurally typed `IProperty`, the
 * port's stand-in for Java's anonymous `IProperty` (issue #191).
 */
export function foreignIProperty<T>(id: string, defaultValue: T): IProperty<T> {
  return {
    getDefault: () => defaultValue,
    getId: () => id,
    getLowerBound: () => Property.NEGATIVE_INFINITY,
    getUpperBound: () => Property.POSITIVE_INFINITY,
  };
}
