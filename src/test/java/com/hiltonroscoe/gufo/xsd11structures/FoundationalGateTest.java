package com.hiltonroscoe.gufo.xsd11structures;

import com.hiltonroscoe.gufo.harness.Bundled;
import com.hiltonroscoe.gufo.harness.gate.CoverageSpec;
import com.hiltonroscoe.gufo.harness.gate.CqCatalog;
import com.hiltonroscoe.gufo.harness.gate.CqSpec;
import com.hiltonroscoe.gufo.harness.gate.Gate;
import com.hiltonroscoe.gufo.harness.gate.GateResult;
import com.hiltonroscoe.gufo.harness.gate.PublicationTransform;
import com.hiltonroscoe.gufo.harness.gate.SupportOntology;
import com.hiltonroscoe.gufo.harness.html.ProvisionExtractor;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.ResIterator;
import org.apache.jena.vocabulary.OWL;
import org.apache.jena.vocabulary.RDF;
import org.junit.jupiter.api.Test;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.parameters.Imports;
import org.semanticweb.owlapi.profiles.OWL2DLProfile;
import org.semanticweb.owlapi.util.SimpleIRIMapper;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The spine declares no domain class. Element declarations are powertypes.
 * Infoset items and datatype classes are imported and not redeclared.
 * A pinned edition in {@code references/} is re-extracted and compared with
 * {@code ontology/extracted-manifest.txt} and {@code ontology/provisions.tsv}.
 */
class FoundationalGateTest {

    private static final String NS = "https://hiltonroscoe.com/ns/gufo/xsdstr#";
    private static final String MARKUP = "https://hiltonroscoe.com/ns/gufo/markup#";
    private static final String CITATION = "https://hiltonroscoe.com/ns/gufo/citation#";
    private static final String INFOSET = "https://hiltonroscoe.com/ns/gufo/infoset#";
    private static final String INFOSET_ITEMS = "https://hiltonroscoe.com/ns/gufo/infoset#information-items";
    private static final String XSDDT = "https://hiltonroscoe.com/ns/gufo/xsddt#";
    private static final String XSDDT_VALUES = "https://hiltonroscoe.com/ns/gufo/xsddt#values";
    private static final List<String> FORBIDDEN_IMPORTS = List.of(
            "https://hiltonroscoe.com/ns/gufo/xml11#",
            "https://hiltonroscoe.com/ns/gufo/xml11#documents",
            "https://hiltonroscoe.com/ns/gufo/xml#",
            "https://hiltonroscoe.com/ns/gufo/xmlns11#",
            "https://hiltonroscoe.com/ns/gufo/xmlns#",
            "https://hiltonroscoe.com/ns/gufo/xpath10#",
            "https://hiltonroscoe.com/ns/gufo/xpath31#",
            "https://hiltonroscoe.com/ns/gufo/xdm#",
            "https://hiltonroscoe.com/ns/gufo/xpath-functions#",
            "https://hiltonroscoe.com/ns/gufo/serialization#");
    private static final List<String> FORBIDDEN_SUBCLASS = List.of(
            "rdfs:subClassOf xml11:Element",
            "rdfs:subClassOf xml11:Document",
            "rdfs:subClassOf xml1:Element",
            "rdfs:subClassOf xml1:Document",
            "rdfs:subClassOf <https://hiltonroscoe.com/ns/gufo/xml11#Element>",
            "rdfs:subClassOf <https://hiltonroscoe.com/ns/gufo/xml11#Document>",
            "rdfs:subClassOf <https://hiltonroscoe.com/ns/gufo/xml#Element>",
            "rdfs:subClassOf <https://hiltonroscoe.com/ns/gufo/xml#Document>",
            "xsdstr:ElementDeclaration rdfs:subClassOf infoset:ElementInformationItem");
    private static final List<String> REQUIRED_CQ = List.of(
            "imports-gufo",
            "imports-markup",
            "imports-infoset",
            "imports-datatypes",
            "element-declaration-categorizes",
            "declaration-is-type",
            "sample-declaration-is-type",
            "sample-item-matches-declaration",
            "assertion-is-constraint",
            "outcome-is-situation",
            "run-is-event",
            "processor-is-object",
            "datatype-is-type",
            "atomic-value-is-abstract",
            "element-aligns-xml11",
            "inconsistent-declaration-as-element",
            "inconsistent-element-rules",
            "inconsistent-assertion-as-run");
    private static final Path ROOT = Path.of(System.getProperty("project.root", ".")).toAbsolutePath();
    private static final Pattern LEAF = Pattern.compile("isLeaf(?:\\s*>)?\\s+true");
    private static final ProvisionExtractor.Conformance CONFORMANCE = ProvisionExtractor.Conformance.RFC_2119;

    @Test
    void spinePassesTheGlobalGate() throws Exception {
        var spine = List.of(
                ROOT.resolve("ontology/foundational.ttl"),
                ROOT.resolve("ontology/foundational-abox.ttl"));
        var files = List.of(
                ROOT.resolve("ontology/foundational.ttl"),
                ROOT.resolve("ontology/foundational-abox.ttl"),
                ROOT.resolve("ontology/components.ttl"),
                ROOT.resolve("ontology/validation.ttl"),
                ROOT.resolve("ontology/alignment.ttl"),
                ROOT.resolve("ontology/references.ttl"),
                ROOT.resolve("ontology/examples.ttl"));
        assertEquals(0, PublicationTransform.countSpecQuotes(NS + "specQuote", files));
        assertEquals(0, domainClassCount(spine));
        assertSpineImports();
        assertNoForbiddenImport(files);
        assertNoRedeclaration(files);
        assertSpecificDeclarationsAreNotItems();
        assertFalse(Files.exists(ROOT.resolve("ontology/smoke-test.ttl")));

        var editions = editionFiles();
        String clauses = Files.readString(ROOT.resolve("ontology/clauses.ttl"), StandardCharsets.UTF_8);
        if (LEAF.matcher(clauses).find()) {
            assertFalse(editions.isEmpty(), "a clause leaf requires a pinned edition in references/");
        }
        String manifest = editionManifest(editions);
        assertEquals(readIfExists(ROOT.resolve("ontology/extracted-manifest.txt")), manifest,
                "ontology/extracted-manifest.txt");
        String provisions = provisionsTable(editions);
        assertEquals(readIfExists(ROOT.resolve("ontology/provisions.tsv")), provisions,
                "ontology/provisions.tsv");

        var cqs = new ArrayList<CqSpec>();
        cqs.addAll(CqCatalog.read(ROOT.resolve("cq/foundational-cq.ttl")));
        cqs.addAll(CqCatalog.read(ROOT.resolve("cq/structures-cq.ttl")));
        var ids = cqs.stream().map(CqSpec::id).toList();
        for (String id : REQUIRED_CQ) {
            assertTrue(ids.contains(id), ids.toString());
        }
        var openWorld = cqs.stream().filter(CqSpec::openWorldNegative).map(CqSpec::id).toList();
        assertTrue(openWorld.isEmpty(), "open-world negative does not count: " + openWorld);

        Path markup = sibling("gufo-markup", "ontology", "foundational.ttl");
        Path citation = sibling("gufo-citation", "ontology", "gufo-citation.ttl");
        Path infoset = sibling("gufo-infoset", "ontology", "foundational.ttl");
        Path items = sibling("gufo-infoset", "ontology", "information-items.ttl");
        Path datatypes = sibling("gufo-xsd11-datatypes", "ontology", "foundational.ttl");
        Path values = sibling("gufo-xsd11-datatypes", "ontology", "values.ttl");
        for (Path required : List.of(markup, citation, infoset, items, datatypes, values)) {
            assertTrue(Files.isRegularFile(required),
                    "sibling ontology is required and was not found: " + required);
        }

        var coverage = new CoverageSpec(
                ROOT.resolve("ontology/clauses.ttl"),
                ROOT.resolve("ontology/coverage.ttl"),
                null, null, null,
                ROOT.resolve("ontology/provisions.tsv"));
        // Components and validation import each other. The harness resolves an
        // import only when that IRI is already loaded or mapped, so both module
        // IRIs are mapped before the file list is loaded.
        var gate = new Gate(NS, files, List.of(
                new SupportOntology(Bundled.GUFO_IRI, Bundled.gufoOntology()),
                new SupportOntology(MARKUP, markup),
                new SupportOntology(CITATION, citation),
                new SupportOntology(INFOSET, infoset),
                new SupportOntology(INFOSET_ITEMS, items),
                new SupportOntology(XSDDT, datatypes),
                new SupportOntology(XSDDT_VALUES, values),
                new SupportOntology(NS + "components", ROOT.resolve("ontology/components.ttl")),
                new SupportOntology(NS + "validation", ROOT.resolve("ontology/validation.ttl"))),
                List.of(Bundled.gufoShapes()), cqs, coverage);
        var result = gate.run();
        assertAcceptedCategorizationReports(result);
    }

    /**
     * Assertion is disjoint with ValidationRun inside the components module.
     * That class stays declared in the validation module. Loading components
     * follows the import and does not union the two files by hand.
     */
    @Test
    void componentsImportDeclaresValidationRun() throws Exception {
        String components = Files.readString(ROOT.resolve("ontology/components.ttl"), StandardCharsets.UTF_8);
        assertTrue(components.contains("<" + NS + "validation>"),
                "components imports the module that declares ValidationRun");
        assertTrue(components.contains("owl:disjointWith xsdstr:ValidationRun"),
                "the disjointness stays in the components module");
        assertFalse(components.contains("xsdstr:ValidationRun a owl:Class"),
                "ValidationRun is not copied into the components module");

        var manager = OWLManager.createOWLOntologyManager();
        var documents = new java.util.LinkedHashMap<String, Path>();
        documents.put(Bundled.GUFO_IRI, Bundled.gufoOntology());
        documents.put(MARKUP, sibling("gufo-markup", "ontology", "foundational.ttl"));
        documents.put(INFOSET, sibling("gufo-infoset", "ontology", "foundational.ttl"));
        documents.put(INFOSET_ITEMS, sibling("gufo-infoset", "ontology", "information-items.ttl"));
        documents.put(XSDDT, sibling("gufo-xsd11-datatypes", "ontology", "foundational.ttl"));
        documents.put(XSDDT_VALUES, sibling("gufo-xsd11-datatypes", "ontology", "values.ttl"));
        documents.put(NS, ROOT.resolve("ontology/foundational.ttl"));
        documents.put(NS + "components", ROOT.resolve("ontology/components.ttl"));
        documents.put(NS + "validation", ROOT.resolve("ontology/validation.ttl"));
        for (var entry : documents.entrySet()) {
            assertTrue(Files.isRegularFile(entry.getValue()), entry.getKey());
            manager.getIRIMappers().add(new SimpleIRIMapper(
                    IRI.create(entry.getKey()), IRI.create(entry.getValue().toUri())));
        }
        var ontology = manager.loadOntologyFromOntologyDocument(
                ROOT.resolve("ontology/components.ttl").toFile());
        var report = new OWL2DLProfile().checkOntology(ontology);
        assertTrue(report.isInProfile(), report.getViolations().toString());
        assertTrue(ontology.isDeclared(
                manager.getOWLDataFactory().getOWLClass(IRI.create(NS + "ValidationRun")),
                Imports.INCLUDED));
    }

    /**
     * A specific declaration is an instance of its powertype and is not a
     * subclass of the information item. The gUFO categorization shape asks
     * for that subclass. Those four reports are the explicit instances; every
     * other gate check still has to pass.
     */
    private static void assertAcceptedCategorizationReports(GateResult result) {
        assertTrue(result.profile().passed(), result.report());
        assertTrue(result.reasoner().passed(), result.report());
        assertTrue(result.useRules().passed(), result.report());
        assertTrue(result.competencyQuestions().stream().allMatch(cq -> cq.passed()), result.report());
        assertTrue(result.coverage() != null && result.coverage().passed(), result.report());
        assertTrue(result.reference() != null && result.reference().passed(), result.report());
        var violations = result.shacl().violations();
        String joined = String.join("\n", violations);
        assertEquals(4, violations.size(), result.report());
        assertTrue(joined.contains("must be subclasses of the categorized base type"), joined);
        assertEquals(2, occurrences(joined, NS + "ElementDeclaration"), joined);
        assertEquals(1, occurrences(joined, NS + "AttributeDeclaration"), joined);
        assertEquals(1, occurrences(joined, NS + "ComplexTypeDefinition"), joined);
    }

    private static int occurrences(String text, String needle) {
        int count = 0;
        for (int at = 0; (at = text.indexOf(needle, at)) >= 0; at += needle.length()) {
            count++;
        }
        return count;
    }

    private static void assertSpineImports() throws Exception {
        String spine = Files.readString(ROOT.resolve("ontology/foundational.ttl"), StandardCharsets.UTF_8);
        int start = spine.indexOf("owl:imports");
        int end = spine.indexOf(';', start);
        Matcher matcher = Pattern.compile("<([^>]+)>").matcher(spine.substring(start, end));
        var found = new TreeSet<String>();
        while (matcher.find()) {
            found.add(matcher.group(1));
        }
        assertEquals(Set.of(
                "http://purl.org/nemo/gufo#",
                MARKUP,
                INFOSET,
                INFOSET_ITEMS,
                XSDDT,
                XSDDT_VALUES), found);
    }

    private static void assertNoForbiddenImport(List<Path> files) throws Exception {
        for (Path file : files) {
            String text = Files.readString(file, StandardCharsets.UTF_8);
            for (String iri : FORBIDDEN_IMPORTS) {
                assertFalse(text.contains("owl:imports <" + iri + ">"),
                        file.getFileName() + " imports " + iri);
            }
            for (String subclass : FORBIDDEN_SUBCLASS) {
                assertFalse(text.contains(subclass), file.getFileName() + " contains " + subclass);
            }
            assertFalse(text.contains("does not exist yet"),
                    file.getFileName() + " says an owner does not exist yet");
        }
    }

    private static void assertSpecificDeclarationsAreNotItems() throws Exception {
        String examples = Files.readString(ROOT.resolve("ontology/examples.ttl"), StandardCharsets.UTF_8);
        assertFalse(examples.contains("rdfs:subClassOf infoset:ElementInformationItem"),
                "a specific declaration is not a subclass of the element information item");
        assertFalse(examples.contains("rdfs:subClassOf infoset:AttributeInformationItem"),
                "a specific declaration is not a subclass of the attribute information item");
        assertFalse(examples.contains("gufo:AbstractIndividualType"),
                "a specific declaration is not an abstract individual");
    }

    private static void assertNoRedeclaration(List<Path> files) throws Exception {
        List<String> forbidden = List.of(
                "infoset:ElementInformationItem a owl:Class",
                "infoset:AttributeInformationItem a owl:Class",
                "infoset:NotationInformationItem a owl:Class",
                "infoset:DocumentInformationItem a owl:Class",
                "xsddt:Datatype a owl:Class",
                "xsddt:AtomicValue a owl:Class",
                "xsddt:SimpleTypeDefinition a owl:Class",
                "xml11:Element a owl:Class",
                "xml1:Element a owl:Class",
                "xsdstr:Document a owl:Class");
        for (Path file : files) {
            String text = Files.readString(file, StandardCharsets.UTF_8);
            for (String declaration : forbidden) {
                assertFalse(text.contains(declaration), file.getFileName() + " redeclares " + declaration);
            }
        }
    }

    private static Path sibling(String repo, String... relative) {
        Path direct = ROOT.resolve("..").resolve(repo);
        for (String part : relative) {
            direct = direct.resolve(part);
        }
        direct = direct.normalize();
        if (Files.isRegularFile(direct)) {
            return direct;
        }
        String env = System.getenv("GUFO_SIBLINGS");
        if (env != null && !env.isBlank()) {
            Path alt = Path.of(env).resolve(repo);
            for (String part : relative) {
                alt = alt.resolve(part);
            }
            if (Files.isRegularFile(alt)) {
                return alt;
            }
        }
        return direct;
    }

    private static int domainClassCount(List<Path> files) {
        int count = 0;
        for (Path file : files) {
            Model model = ModelFactory.createDefaultModel();
            model.read(file.toUri().toString(), "TTL");
            ResIterator classes = model.listSubjectsWithProperty(RDF.type, OWL.Class);
            while (classes.hasNext()) {
                var resource = classes.next();
                if (resource.isURIResource() && resource.getURI().startsWith(NS)) {
                    count++;
                }
            }
        }
        return count;
    }

    private static List<Path> editionFiles() throws Exception {
        Path references = ROOT.resolve("references");
        if (!Files.isDirectory(references)) {
            return List.of();
        }
        try (var walk = Files.walk(references)) {
            return walk.filter(Files::isRegularFile)
                    .filter(FoundationalGateTest::isEdition)
                    .sorted()
                    .toList();
        }
    }

    private static boolean isEdition(Path file) {
        String name = file.getFileName().toString().toLowerCase(Locale.ROOT);
        return name.endsWith(".html")
                || name.endsWith(".htm")
                || name.endsWith(".xhtml")
                || name.endsWith(".xml")
                || name.endsWith(".txt");
    }

    private static String editionManifest(List<Path> editions) throws Exception {
        var out = new StringBuilder();
        for (Path file : editions) {
            var manifest = extract(file);
            out.append("FILE ").append(ROOT.relativize(file).toString().replace('\\', '/')).append('\n');
            out.append("SECTIONS\n");
            for (var section : manifest.sections()) {
                out.append(section.id()).append('\t')
                        .append(section.parentId() == null ? "" : section.parentId()).append('\t')
                        .append(oneLine(section.title())).append('\n');
            }
            out.append("PRODUCTIONS\n");
            for (var production : manifest.productions()) {
                out.append(production.id()).append('\t')
                        .append(production.name()).append('\t')
                        .append(production.sectionId()).append('\n');
            }
            out.append("PROVISIONS\n");
            out.append(ProvisionExtractor.requirementsTable(manifest));
        }
        return out.toString();
    }

    private static String provisionsTable(List<Path> editions) throws Exception {
        var out = new StringBuilder();
        for (Path file : editions) {
            out.append(ProvisionExtractor.requirementsTable(extract(file)));
        }
        return out.toString();
    }

    private static ProvisionExtractor.Manifest extract(Path file) throws Exception {
        String text = Files.readString(file, StandardCharsets.UTF_8);
        String name = file.getFileName().toString().toLowerCase(Locale.ROOT);
        if (name.endsWith(".txt")) {
            return ProvisionExtractor.extractText(text, CONFORMANCE);
        }
        return ProvisionExtractor.extractHtml(text, CONFORMANCE);
    }

    private static String oneLine(String text) {
        return text.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ');
    }

    private static String readIfExists(Path file) throws Exception {
        if (!Files.isRegularFile(file)) {
            return "";
        }
        return Files.readString(file, StandardCharsets.UTF_8);
    }
}
