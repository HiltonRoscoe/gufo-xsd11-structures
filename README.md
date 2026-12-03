# gUFO-XSD 1.1 Part 1 Structures

A gUFO specification ontology of W3C XML Schema Definition Language (XSD) 1.1 Part 1: Structures, W3C Recommendation 5 April 2012. Namespace `https://hiltonroscoe.com/ns/gufo/xsdstr#`. Turtle prefix `xsdstr`.

The gate is `com.hiltonroscoe.gufo:gufo-harness`. This repository does not vendor gUFO or the gUFO shapes. `Bundled.gufoOntology()` and `Bundled.gufoShapes()` supply them. Manifest and registry terms are `https://hiltonroscoe.com/ns/gufo/coverage#`, prefix `cov`, from `com.hiltonroscoe.gufo:gufo-coverage`. The spine declares `cov:clauseNumber` and does not import the vocabulary.

## Edition

W3C XML Schema Definition Language (XSD) 1.1 Part 1: Structures, W3C Recommendation 5 April 2012. The pinned copy is `references/REC-xmlschema11-1-20120405.html`. No corrigendum is in force. XML Schema Part 1: Structures Second Edition, 28 October 2004, is an earlier edition. It is cited and not imported. The Primer and the schema-component designators Candidate Recommendation stay citations.

## Component decision

An element declaration is a powertype over element information items. It is a `gufo:Type`. It is not an element and not a subclass of the element information item. An assertion is a `markup:Constraint`. A validation outcome is a situation. A validation run is an event. The processor is an object. There is no class named Document. The components module imports the validation module. `ValidationRun` stays declared there, so the disjointness in the components module is OWL 2 DL when that module is loaded on its own. The class is not copied.

## Reference decisions

The bibliographic entry for the infoset names XML Information Set (Second Edition), 4 February 2004. That is the modeled edition, so the spine imports `https://hiltonroscoe.com/ns/gufo/infoset#` and `https://hiltonroscoe.com/ns/gufo/infoset#information-items`. Information items are not redeclared.

The bibliographic entry for datatypes names XML Schema Version 1.1 Part 2: Datatypes, W3C Recommendation 5 April 2012. The spine imports `https://hiltonroscoe.com/ns/gufo/xsddt#` and `https://hiltonroscoe.com/ns/gufo/xsddt#values` at `2d5a1163de507439da746c42cb012625c5a865ce`. A datatype is `xsddt:Datatype`, a `gufo:Type`. An atomic value is `xsddt:AtomicValue`. Those classes are not redeclared.

Section 1.4 leaves the XML 1.0 and XML 1.1 definitions implementation-defined, and the bibliographic entries allow a later edition. XML 1.0 Fifth Edition, XML 1.1 Second Edition, Namespaces in XML 1.0 Third Edition, and Namespaces in XML 1.1 Second Edition are citations plus `markup:alignsWith`. They are not imports. `xml11:Element` and `xml1:Element` are not redeclared as classes.

Assertions use XPath 2.0 (Second Edition), 14 December 2010. No ontology models that language. The assertion and type-alternative leaves are recorded. This ontology does not import XPath 1.0 or XPath 3.1 as the assertion language. The owner `https://hiltonroscoe.com/ns/gufo/xdm#` has no repository.

## Gate

```powershell
.\ci\gate.ps1
```

On a Unix checkout, `./mvnw test`. Sibling checkouts `../gufo-markup`, `../gufo-citation`, `../gufo-infoset`, and `../gufo-xsd11-datatypes` supply the imports. `GUFO_SIBLINGS` may point at a directory that holds those checkouts when they are not siblings of this repository.

The gate is the OWL 2 DL profile, HermiT consistency and coherence, gUFO SHACL, the gUFO use-rules audit, the competency catalog, clause coverage, and the reference audit. `cq/foundational-cq.ttl` and `cq/structures-cq.ttl` are the question lists. A negative is an inconsistency probe or an asserted `owl:disjointWith`.

Definitions in the Turtle are original wording. `xsdstr:specQuote` is declared and unused.

## Event-B

Clauses 3.2 and 5.2 are a transition. A schema processor assesses an attribute and ends valid when that attribute was strictly assessed and locally valid, invalid when it was strictly assessed and not locally valid, and notKnown otherwise. The development is `eventb/schema-assessment/`. The clause-by-clause registry is `eventb/schema-assessment-coverage.ttl`. It does not import a reasoned module, and no reasoned module imports the Event-B coverage vocabulary.

The element outcome in clause 3.3 stays recorded. The checker rejects the descendant condition, so the development does not replace that condition with a boolean. Datatype assessment, markup, and the infoset are already upstream and are not restated.

## Layout

```
references/REC-xmlschema11-1-20120405.html
ontology/foundational.ttl       spine. Imports gUFO, markup, infoset, and datatypes. No domain class
ontology/components.ttl         powertypes, components, and the schema-document element
ontology/validation.ttl         processor, validation run, and outcome
ontology/alignment.ttl          markup:alignsWith only
ontology/references.ttl         citation records
ontology/examples.ttl           specific declarations, one validation run
ontology/clauses.ttl            leaf manifest
ontology/coverage.ttl           one Coverage- entry per leaf
cq/                             competency-question catalogs
eventb/schema-assessment/       Camille context, abstract machine, concrete machine
eventb/schema-assessment-coverage.ttl
docs/clause-map.md
```
