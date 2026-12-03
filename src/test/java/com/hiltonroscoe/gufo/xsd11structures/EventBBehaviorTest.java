package com.hiltonroscoe.gufo.xsd11structures;

import com.hiltonroscoe.gufo.harness.eventb.CamilleProject;
import com.hiltonroscoe.gufo.harness.eventb.EventBText;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Attribute schema-validity assessment is the clause 3.2 and 5.2 transition.
 * Camille text is the source. The test generates the Rodin save, checks it
 * against the coverage rows, and walks the concrete states. The element
 * outcome rule is the sentence the checker rejects.
 */
class EventBBehaviorTest {

    private static final Path ROOT = Path.of(System.getProperty("project.root", ".")).toAbsolutePath();
    private static final String VOCABULARY = "https://hiltonroscoe.com/ns/gufo/eventb-coverage#";
    private static final String ELEMENT_OUTCOME =
            "validity \u2254 {valid\u2223strictlyAssessed(item\u21a6schema)=TRUE"
                    + "\u2227locallyValid(item\u21a6declaration)=TRUE"
                    + "\u2227children\u2229{invalid}=\u2205"
                    + "\u2227wildcards\u2229{notKnown}=\u2205}";

    private static Path project;

    @BeforeAll
    static void translateCamille() throws Exception {
        project = CamilleProject.generate(ROOT.resolve("eventb/schema-assessment"));
    }

    @Test
    void reasonedModulesDoNotImportTheEventBVocabulary() throws Exception {
        List<Path> files = new ArrayList<>();
        try (var ontology = Files.list(ROOT.resolve("ontology"))) {
            ontology.filter(path -> path.toString().endsWith(".ttl")).forEach(files::add);
        }
        try (var questions = Files.list(ROOT.resolve("cq"))) {
            questions.filter(path -> path.toString().endsWith(".ttl")).forEach(files::add);
        }
        for (Path file : files) {
            String text = Files.readString(file, StandardCharsets.UTF_8);
            assertFalse(text.contains(VOCABULARY), file + " names the Event-B coverage vocabulary");
            assertFalse(text.contains("eventb/"), file + " points at the Event-B directory");
        }
    }

    @Test
    void assessmentEndsInvalidExactlyWhenTheAttributeFails() throws Exception {
        String registry = registry();
        assertDoesNotImportTheDomain(registry);
        assertTrue(registry.contains("event: "));
        Set<String> ids = EventBText.check(project, registry, "xsdstr:EventB-");
        for (String id : List.of(
                "xsdstr:EventB-assess",
                "xsdstr:EventB-accept",
                "xsdstr:EventB-reject",
                "xsdstr:EventB-unknown",
                "xsdstr:EventB-element-outcome",
                "xsdstr:EventB-3_12-test",
                "xsdstr:EventB-3_13-test",
                "xsdstr:EventB-3_16",
                "xsdstr:EventB-D",
                "xsdstr:EventB-1_4-edition")) {
            assertTrue(ids.contains(id), id);
        }
        List<String> variables = List.of("phase", "failed");
        Set<String> seen = walk(
                project.resolve("SchemaAssessment_flag.bum"),
                variables,
                state -> "invalid".equals(state.get("phase")) == "TRUE".equals(state.get("failed")));
        assertEquals(Set.of(
                "pending,FALSE",
                "valid,FALSE",
                "invalid,TRUE",
                "notKnown,FALSE"), seen);
        Map<String, EventSpec> events = events(project.resolve("SchemaAssessment_flag.bum"));
        assertTrue(events.get("accept").guards.contains("attributeStrict(attr\u21a6schema)=TRUE"));
        assertTrue(events.get("accept").guards.contains("attributeValid(attr\u21a6declaration)=TRUE"));
        assertTrue(events.get("reject").guards.contains("attributeValid(attr\u21a6declaration)=FALSE"));
        assertTrue(events.get("unknown").guards.contains("attributeStrict(attr\u21a6schema)=FALSE"));
        assertEquals("assess", events.get("accept").refines);
        assertEquals("assess", events.get("reject").refines);
        assertEquals("assess", events.get("unknown").refines);
        Map<String, String> valid = Map.of("phase", "valid", "failed", "FALSE");
        Map<String, String> invalid = Map.of("phase", "invalid", "failed", "TRUE");
        Map<String, String> unknown = Map.of("phase", "notKnown", "failed", "FALSE");
        for (String label : List.of("accept", "reject", "unknown")) {
            assertFalse(enabled(events.get(label), valid, variables));
            assertFalse(enabled(events.get(label), invalid, variables));
            assertFalse(enabled(events.get(label), unknown, variables));
        }
        String camille = camilleText();
        assertFalse(camille.contains("\u2223"), "the element outcome is not weakened into Camille");
        assertFalse(camille.contains("children"), "a descendant condition is not weakened into Camille");
        assertRejected(registry, ELEMENT_OUTCOME);
        String context = Files.readString(project.resolve("XsdstrAssessment.buc"), StandardCharsets.UTF_8);
        assertFalse(context.contains("org.eventb.core.identifier=\"skip\""));
        assertFalse(context.contains("org.eventb.core.identifier=\"lax\""));
        assertFalse(context.contains("org.eventb.core.identifier=\"strict\""));
    }

    private static void assertRejected(String registry, String formula) {
        IllegalArgumentException rejected = assertThrows(
                IllegalArgumentException.class, () -> EventBText.parseAssignment(formula));
        assertTrue(registry.contains(rejected.getMessage()), rejected.getMessage());
    }

    private static String camilleText() throws Exception {
        StringBuilder text = new StringBuilder();
        try (var paths = Files.list(ROOT.resolve("eventb/schema-assessment"))) {
            for (Path path : paths.toList()) {
                if (path.toString().endsWith(".camille")) {
                    text.append(Files.readString(path, StandardCharsets.UTF_8));
                }
            }
        }
        return text.toString();
    }

    private static String registry() throws Exception {
        return Files.readString(
                ROOT.resolve("eventb/schema-assessment-coverage.ttl"), StandardCharsets.UTF_8);
    }

    private static void assertDoesNotImportTheDomain(String registry) {
        assertFalse(registry.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xsdstr#"));
        assertFalse(registry.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xsdstr#>"));
        assertFalse(registry.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xsddt#"));
        assertFalse(registry.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/infoset#"));
        assertFalse(registry.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/markup#"));
        assertFalse(registry.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xdm#"));
        assertFalse(registry.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xml#"));
    }

    private static Set<String> walk(Path machine, List<String> variables, java.util.function.Predicate<Map<String, String>> glue)
            throws Exception {
        Map<String, EventSpec> specs = events(machine);
        Map<String, String> start = apply(new LinkedHashMap<>(), specs.get("INITIALISATION").actions);
        Set<String> seen = new LinkedHashSet<>();
        ArrayDeque<Map<String, String>> pending = new ArrayDeque<>();
        pending.add(start);
        while (!pending.isEmpty()) {
            Map<String, String> state = pending.remove();
            String key = key(variables, state);
            if (!seen.add(key)) {
                continue;
            }
            assertTrue(glue.test(state), key);
            for (EventSpec event : specs.values()) {
                if (event.label.equals("INITIALISATION") || !enabled(event, state, variables)) {
                    continue;
                }
                pending.add(apply(state, event.actions));
            }
        }
        return seen;
    }

    private static boolean enabled(EventSpec event, Map<String, String> state, List<String> variables) {
        for (String guard : event.guards) {
            if (guard.contains("\u2208") || !guard.contains("=")) {
                continue;
            }
            int eq = guard.indexOf('=');
            String left = guard.substring(0, eq);
            String right = guard.substring(eq + 1);
            if (!variables.contains(left)) {
                continue;
            }
            if (!right.equals(state.get(left))) {
                return false;
            }
        }
        return true;
    }

    private static Map<String, String> apply(Map<String, String> state, List<String> actions) {
        Map<String, String> next = new LinkedHashMap<>(state);
        for (String action : actions) {
            if (action.contains(":\u2208")) {
                throw new AssertionError("concrete action is nondeterministic: " + action);
            }
            int becomes = action.indexOf(" \u2254 ");
            if (becomes < 0) {
                throw new AssertionError("unparsed action " + action);
            }
            next.put(action.substring(0, becomes), action.substring(becomes + " \u2254 ".length()));
        }
        return next;
    }

    private static String key(List<String> variables, Map<String, String> state) {
        return variables.stream().map(state::get).collect(Collectors.joining(","));
    }

    private static Map<String, EventSpec> events(Path file) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(false);
        Document document = factory.newDocumentBuilder().parse(file.toFile());
        Map<String, EventSpec> specs = new LinkedHashMap<>();
        collect(document.getDocumentElement(), specs);
        return specs;
    }

    private static void collect(Element element, Map<String, EventSpec> specs) {
        if (element.getTagName().endsWith(".event")) {
            String label = element.getAttribute("org.eventb.core.label");
            specs.put(label, eventSpec(label, element));
        }
        NodeList children = element.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child instanceof Element nested) {
                collect(nested, specs);
            }
        }
    }

    private static EventSpec eventSpec(String label, Element event) {
        List<String> guards = new ArrayList<>();
        List<String> actions = new ArrayList<>();
        String refines = "";
        NodeList children = event.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (!(child instanceof Element nested)) {
                continue;
            }
            if (nested.getTagName().endsWith(".guard")) {
                guards.add(nested.getAttribute("org.eventb.core.predicate"));
            } else if (nested.getTagName().endsWith(".action")) {
                actions.add(nested.getAttribute("org.eventb.core.assignment"));
            } else if (nested.getTagName().endsWith(".refinesEvent")) {
                refines = nested.getAttribute("org.eventb.core.target");
            }
        }
        return new EventSpec(label, guards, actions, refines);
    }

    private record EventSpec(String label, List<String> guards, List<String> actions, String refines) {
    }
}
