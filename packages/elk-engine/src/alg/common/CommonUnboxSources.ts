// SPDX-License-Identifier: EPL-2.0
import { PROPERTY_RETURN_VALUE } from '../../java/lang/Unbox.js';

/**
 * The null expressions that more than one unboxing site of `alg.common` names, as the JVM's NullPointerException words
 * them. Port-local, like `alg/layered/LayeredUnboxSources.ts`: the Java has no such class. A text that one site uses
 * stays at that site.
 */

/** `PortAdapter.getProperty(IProperty)`. */
export const PORT_ADAPTER_PROPERTY = PROPERTY_RETURN_VALUE(
  'org.eclipse.elk.core.util.adapters.GraphAdapters$PortAdapter',
);
