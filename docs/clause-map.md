# Clause-to-phase map

W3C XML Schema Definition Language (XSD) 1.1 Part 1: Structures, W3C Recommendation 5 April 2012. No corrigendum is in force. The pinned copy is `references/REC-xmlschema11-1-20120405.html`.

Namespace `https://hiltonroscoe.com/ns/gufo/xsdstr#`. Turtle prefix `xsdstr`.

XML Schema Part 1: Structures Second Edition, 28 October 2004, is an earlier edition. Citation only. It is not imported.

## Element declarations

An element declaration is a powertype over element information items. It is a `gufo:Type`. It is not an element, not an element information item, and not a subclass of `infoset:ElementInformationItem`. A specific declaration is explicitly an instance of that powertype and a higher-order type. It is not a subclass of `infoset:ElementInformationItem` and it is not an abstract individual. An information item is an instance of the specific declaration. The gUFO categorization shape still reports those instances, because it requires the subclass facet this ontology does not assert. An attribute declaration is a powertype over attribute information items. A complex type definition is a powertype over element information items and is disjoint with an element declaration. A specific attribute declaration or complex type definition is likewise not a subclass of the information item and not an abstract individual.

## Assertions and assessment

An assertion is a `markup:Constraint`. A validation outcome is a situation. A validation run is an event. The processor is an object, a kind of functional complex. The run is not the processor, and an assertion is not the run.

## How this ontology refers to others

| Construct | Relation | Where it is written |
|---|---|---|
| gUFO | Import | The spine and every reasoned module |
| markup | Import | The spine. Publication, formal language, constraint, violation, and alignsWith |
| citation vocabulary | Import of the citation module only | `ontology/references.ttl`. The spine does not import it |
| XML Information Set (Second Edition), 4 February 2004 | Import | The bibliographic entry names that edition, and that is the modeled edition. Information items are not redeclared |
| XSD 1.1 Part 2: Datatypes, 5 April 2012 | Import at `2d5a1163de507439da746c42cb012625c5a865ce` | A datatype is `xsddt:Datatype`, a `gufo:Type`. An atomic value is `xsddt:AtomicValue`. A simple type definition is `xsddt:SimpleTypeDefinition`. None of those classes is redeclared |
| XML 1.0 Fifth Edition, 26 November 2008 | Citation and alignsWith | Section 1.4 also allows XML 1.1, and the bibliographic entry allows a later edition. Not an import. `SchemaDocumentElement` aligns with the XML 1.0 element as a named individual |
| XML 1.1 Second Edition, 16 August 2006 | Citation and alignsWith | Same section. Not an import. `SchemaDocumentElement` aligns with `xml11:Element` as a named individual |
| Namespaces in XML 1.0 Third Edition, 8 December 2009 | Citation | Section 1.4 also allows the 1.1 definitions. Not an import |
| Namespaces in XML 1.1 Second Edition, 16 August 2006 | Citation | Same section. Not an import |
| XPath 2.0 (Second Edition), 14 December 2010 | Citation, leaves recorded | No ontology. Assertion and type-alternative tests stay recorded. XPath 1.0 and XPath 3.1 are not imported as the assertion language |
| XDM and Functions and Operators, 14 December 2010 | Citation | `https://hiltonroscoe.com/ns/gufo/xdm#` and `https://hiltonroscoe.com/ns/gufo/xpath-functions#` have no repository. No import and no class |
| XML Schema Part 0: Primer Second Edition, 28 October 2004 | Citation | Not a second language |
| XML Schema: Component Designators, Candidate Recommendation 19 January 2010 | Citation | Not axiomatized |
| XSD 1.0 Structures Second Edition, 28 October 2004 | Citation | Earlier edition. No modeledBy |
| RFC 2119 and XPointer Framework | Citation | No ontology |

`infoset:ElementInformationItem`, `xsddt:Datatype`, `xsddt:AtomicValue`, and `xsddt:SimpleTypeDefinition` are not redeclared. `xml11:Element` and `xml1:Element` are named individuals in the alignment module, not classes.

## Phases

| Phase | Module | Leaves |
|---|---|---|
| P1 | `ontology/components.ttl`, `ontology/validation.ttl` | 1.1, 1.4, 2.2, 2.3, 2.4, 2.5, 3.2, 3.3, 3.4, 3.5, 3.6, 3.7, 3.8, 3.9, 3.10, 3.11, 3.12, 3.13, 3.14, 3.15, 3.16, 3.17, 5.2, 5.4, D |

The leaf enumeration is `ontology/clauses.ttl`. Coverage is `ontology/coverage.ttl`.

## Leaf status

- 1.1 encoded by the recommendation. The earlier edition, the Primer, and the component-designators Candidate Recommendation are cited.
- 1.4 encoded by the implementation-defined choice of XML edition definitions. Neither XML ontology is imported.
- 2.2 encoded by `SchemaComponent`. Declarations and type definitions that classify information items are types, not components.
- 2.3 encoded by `SchemaConstraint`.
- 2.4 encoded by `SchemaProcessor`.
- 2.5 encoded by `ValidationOutcome`.
- 3.2 encoded by `AttributeDeclaration`, a powertype.
- 3.3 encoded by `ElementDeclaration`, a powertype.
- 3.4 encoded by `ComplexTypeDefinition`, a powertype.
- 3.5 encoded by `AttributeUse`.
- 3.6 encoded by `AttributeGroupDefinition`.
- 3.7 encoded by `ModelGroupDefinition`.
- 3.8 encoded by `ModelGroup`.
- 3.9 encoded by `Particle`.
- 3.10 encoded by `Wildcard`.
- 3.11 encoded by `IdentityConstraintDefinition`.
- 3.12 recorded. A type alternative is selected by an XPath 2.0 test. No ontology models that language. The component remains.
- 3.13 recorded. An assertion test is an XPath 2.0 expression. No ontology models that language. This ontology does not import an XPath 1.0 ontology or an XPath 3.1 ontology as the assertion language. The assertion remains a constraint.
- 3.14 encoded by `NotationDeclaration`.
- 3.15 encoded by `Annotation`.
- 3.16 encoded by `xsddt:SimpleTypeDefinition`, imported and not redeclared.
- 3.17 encoded by `Schema`.
- 5.2 encoded by `ValidationRun`.
- 5.4 encoded by `ConformingProcessor`.
- D recorded. The property tables stay with the infoset. The item classes are imported and not redeclared.

Later productions, including schema composition in section 4 and the validation-rule subsections, are not leaves of this claim. There is no class named Document.
