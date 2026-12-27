// SPDX-License-Identifier: EPL-2.0
// Helper 2 of 3 of the recorder tools/vectors/LayeredFrameworkVectors.java (issue #143):
// the metadata service dump.
// The JSON helpers, the LGraph Dump and the C4 Encoder are in tools/vectors/shared/LayeredGraphRecorder.java (issue #211).
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.lang.reflect.Field;
import java.util.*;
import org.eclipse.elk.core.data.LayoutAlgorithmData;
import org.eclipse.elk.core.data.LayoutCategoryData;
import org.eclipse.elk.core.data.LayoutMetaDataService;
import org.eclipse.elk.core.data.LayoutOptionData;
import org.eclipse.elk.core.util.InstancePool;
import org.eclipse.elk.core.util.Pair;
import org.eclipse.elk.graph.properties.Property;

abstract class LayeredFrameworkVectorsDump extends LayeredFrameworkVectorsModel {

    // ------------------------------------------------------------------------------------------------------------
    // Metadata service dump (MetaDataVectors' service format)

    static final class MetaData {
        final LayoutMetaDataService svc;
        final Encoder enc = new Encoder(new IdentityHashMap<>(), false, true);

        MetaData(LayoutMetaDataService svc) {
            this.svc = svc;
        }

        Map<String, Object> service() {
            Map<String, Object> result = new TreeMap<>();
            List<Object> options = new ArrayList<>();
            for (LayoutOptionData o : svc.getOptionData()) {
                Map<String, Object> m = option(o);
                m.put("dependencies", dependencies(o));
                options.add(m);
            }
            List<Object> categories = new ArrayList<>();
            for (LayoutCategoryData c : svc.getCategoryData()) {
                Map<String, Object> m = category(c);
                List<Object> ids = new ArrayList<>();
                c.getLayouters().forEach(a -> ids.add(a.getId()));
                m.put("layouters", ids);
                categories.add(m);
            }
            List<Object> algorithms = new ArrayList<>();
            for (LayoutAlgorithmData a : svc.getAlgorithmData()) {
                Map<String, Object> m = algorithm(a);
                m.put("knownOptions", knownOptions(a));
                algorithms.add(m);
            }
            result.put("options", options);
            result.put("categories", categories);
            result.put("algorithms", algorithms);
            return result;
        }

        private List<Object> dependencies(LayoutOptionData o) {
            List<Object> deps = new ArrayList<>();
            for (Pair<LayoutOptionData, Object> p : o.getDependencies()) {
                Map<String, Object> m = new TreeMap<>();
                m.put("target", p.getFirst().getId());
                m.put("value", enc.encode(p.getSecond(), 0));
                deps.add(m);
            }
            return deps;
        }

        private List<Object> knownOptions(LayoutAlgorithmData a) {
            List<Object> known = new ArrayList<>();
            for (String id : a.getKnownOptionIds()) {
                Map<String, Object> m = new TreeMap<>();
                m.put("id", id);
                m.put("default", enc.encode(a.getDefaultValue(id), 0));
                known.add(m);
            }
            return known;
        }

        private Map<String, Object> option(LayoutOptionData o) {
            Map<String, Object> m = new TreeMap<>();
            m.put("id", o.getId());
            m.put("group", o.getGroup());
            m.put("name", o.getName());
            m.put("description", o.getDescription());
            m.put("type", o.getType().name());
            m.put("optionClass", o.getOptionClass().getSimpleName());
            m.put("default", enc.encode(o.getDefault(), 0));
            m.put("lowerBound", enc.encode(bound(o.getLowerBound()), 0));
            m.put("upperBound", enc.encode(bound(o.getUpperBound()), 0));
            m.put("targets", names(o.getTargets()));
            m.put("visibility", o.getVisibility() == null ? null : o.getVisibility().name());
            m.put("legacyIds", o.getLegacyIds() == null ? null : Arrays.asList(o.getLegacyIds()));
            return m;
        }

        private Map<String, Object> category(LayoutCategoryData c) {
            Map<String, Object> m = new TreeMap<>();
            m.put("id", c.getId());
            m.put("name", c.getName());
            m.put("description", c.getDescription());
            return m;
        }

        private Map<String, Object> algorithm(LayoutAlgorithmData a) {
            Map<String, Object> m = new TreeMap<>();
            m.put("id", a.getId());
            m.put("name", a.getName());
            m.put("description", a.getDescription());
            m.put("category", a.getCategoryId());
            m.put("bundleName", a.getBundleName());
            m.put("definingBundleId", a.getDefiningBundleId());
            m.put("previewImagePath", a.getPreviewImagePath());
            m.put("supportedFeatures", names(a.getSupportedFeatures()));
            m.put("validatorClass", a.getValidatorClass() == null ? null : a.getValidatorClass().getSimpleName());
            m.put("factoryClass", factoryClass(a.getInstancePool()));
            return m;
        }

        private String factoryClass(InstancePool<?> pool) {
            try {
                Field f = InstancePool.class.getDeclaredField("factory");
                f.setAccessible(true);
                Object factory = f.get(pool);
                return factory == null ? null : factory.getClass().getName();
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("cannot read the provider factory class", e);
            }
        }

        private Object bound(Object b) {
            return b == Property.NEGATIVE_INFINITY || b == Property.POSITIVE_INFINITY ? null : b;
        }
    }
}
