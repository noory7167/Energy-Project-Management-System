--
-- PostgreSQL database dump
--

\restrict KsD8wTISpRVdieHqeD8BnMDpRpMmmhqbcfuYXSMyUobQhRHFZtRVhZczDyVDyQG

-- Dumped from database version 18.6
-- Dumped by pg_dump version 18.6

-- Started on 2026-12-07 15:00:37

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- TOC entry 5087 (class 0 OID 16776)
-- Dependencies: 219
-- Data for Name: app_user; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.app_user VALUES (1, 'Ahmad Saleh', 'ahmad.director', 'hash_demo_001', NULL, 'Director');
INSERT INTO public.app_user VALUES (2, 'Sara Khalil', 'sara.manager', 'hash_demo_002', NULL, 'Manager');
INSERT INTO public.app_user VALUES (3, 'Omar Hassan', 'omar.technical', 'hash_demo_003', NULL, 'Technical Team');
INSERT INTO public.app_user VALUES (4, 'Lina Ahmad', 'lina.procurement', 'hash_demo_004', NULL, 'Procurement Team');
INSERT INTO public.app_user VALUES (5, 'Khaled Ali', 'khaled.monitoring', 'hash_demo_005', NULL, 'Monitoring and Evaluation');


--
-- TOC entry 5095 (class 0 OID 16822)
-- Dependencies: 227
-- Data for Name: project; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.project VALUES (1, 'REF-100', 'Solar School Project', 'Solar Energy', 'Nablus', 'Solar power system for Al Amal School', '2026-01-01', '2026-06-30', NULL, 50000.00, 52000.00, 'ILS', 'Implementation');
INSERT INTO public.project VALUES (2, 'REF-101', 'Hospital Solar Project', 'Solar Energy', 'Ramallah', 'Solar power system for Al Noor Hospital', '2026-02-01', '2026-08-30', NULL, 80000.00, 80000.00, 'ILS', 'Tendering');
INSERT INTO public.project VALUES (3, 'REF-102', 'Municipality Solar Project', 'Solar Energy', 'Ramallah', 'Solar energy system for municipality facilities', '2026-03-01', '2026-09-30', NULL, 60000.00, 60000.00, 'ILS', 'Funding Approved');
INSERT INTO public.project VALUES (4, 'REF-103', 'School Energy Project', 'Solar Energy', 'Nablus', 'Renewable energy system for public schools', '2026-04-01', '2026-10-30', NULL, 45000.00, 45000.00, 'ILS', 'Concept Note Preparation');
INSERT INTO public.project VALUES (5, 'REF-104', 'Community Solar Project', 'Solar Energy', 'Jerusalem', 'Solar energy system for community facilities', '2026-05-01', '2026-12-30', NULL, 70000.00, 70000.00, 'ILS', 'Registered');


--
-- TOC entry 5089 (class 0 OID 16788)
-- Dependencies: 221
-- Data for Name: conceptnote; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.conceptnote VALUES (1, 1, 'Solar energy proposal for a public school.', 'Reduce electricity costs.', 'Install a solar power system at Al Amal School.', 'Site inspection and system installation.', 'Solar power system installed.', 'Lower electricity expenses.', 50000.00, 'files/concept_1.pdf', '2025-12-01', '2025-12-10', 'Reviewed', 'Approved', 'DON-1001', 'The proposal meets the technical requirements.');
INSERT INTO public.conceptnote VALUES (2, 2, 'Solar energy proposal for a hospital.', 'Provide reliable electricity.', 'Install a solar power system at Al Noor Hospital.', 'Technical study and installation.', 'Solar system ready for operation.', 'Improved energy reliability.', 80000.00, 'files/concept_2.pdf', '2026-01-01', '2026-01-15', 'Reviewed', 'Approved', 'DON-1002', 'The proposal is approved.');
INSERT INTO public.conceptnote VALUES (4, 4, 'Solar energy proposal for public schools.', 'Support renewable energy in schools.', 'Install solar systems in selected schools.', 'Site assessment and system design.', 'Solar systems prepared for installation.', 'Improved energy efficiency.', 45000.00, 'files/concept_4.pdf', '2026-03-01', NULL, 'In Preparation', 'Pending', NULL, NULL);
INSERT INTO public.conceptnote VALUES (5, 5, 'Solar energy proposal for community facilities.', 'Provide clean energy to community facilities.', 'Install a solar energy system for community use.', 'Initial study and cost estimation.', 'A complete project proposal.', 'Increased use of renewable energy.', 70000.00, 'files/concept_5.pdf', '2026-04-01', NULL, 'In Preparation', 'Pending', NULL, NULL);
INSERT INTO public.conceptnote VALUES (3, 3, 'Solar energy proposal for municipality facilities.', 'Reduce public energy expenses.', 'Install solar panels at municipality facilities.', 'Facility assessment and installation.', 'Solar panels installed.', 'Reduced electricity costs.', 60000.00, 'files/concept_3.pdf', '2026-02-01', '2026-02-15', 'Reviewed', 'Approved', 'DON-1003', 'The proposal has been reviewed and approved.');


--
-- TOC entry 5093 (class 0 OID 16806)
-- Dependencies: 225
-- Data for Name: organization; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.organization VALUES (1, 'Al Amal School', 'School', true, false, false, 'Ahmad Ali', NULL, NULL, 'Nablus, Palestine');
INSERT INTO public.organization VALUES (2, 'Al Noor Hospital', 'Hospital', true, false, false, 'Sara Omar', NULL, NULL, 'Ramallah, Palestine');
INSERT INTO public.organization VALUES (3, 'Ramallah Municipality', 'Municipality', true, false, false, 'Khaled Saleh', NULL, NULL, 'Ramallah, Palestine');
INSERT INTO public.organization VALUES (4, 'Green Energy Fund', 'Foundation', false, true, false, 'Lina Hassan', NULL, NULL, 'Jerusalem, Palestine');
INSERT INTO public.organization VALUES (5, 'Sun Power Company', 'Company', false, false, true, 'Omar Khalil', NULL, NULL, 'Nablus, Palestine');
INSERT INTO public.organization VALUES (6, 'Bright Solar Company', 'Company', false, false, true, NULL, NULL, NULL, NULL);
INSERT INTO public.organization VALUES (7, 'Future Energy Company', 'Company', false, false, true, NULL, NULL, NULL, NULL);


--
-- TOC entry 5091 (class 0 OID 16797)
-- Dependencies: 223
-- Data for Name: funding; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.funding VALUES (1, 1, 4, 50000.00, 'ILS', '2026-01-10', 'Approved', 50000.00, 20000.00, '2026-06-01', 30000.00, '2026-12-31');
INSERT INTO public.funding VALUES (2, 2, 4, 80000.00, 'ILS', '2026-02-10', 'Approved', 80000.00, 40000.00, '2026-06-01', 40000.00, '2026-12-31');
INSERT INTO public.funding VALUES (3, 3, 4, 60000.00, 'ILS', '2026-03-10', 'Approved', 60000.00, 10000.00, '2026-06-01', 50000.00, '2026-12-31');
INSERT INTO public.funding VALUES (4, 4, 4, 45000.00, 'ILS', '2026-04-10', 'Pending', 0.00, 0.00, NULL, 45000.00, '2027-01-31');
INSERT INTO public.funding VALUES (5, 5, 4, 70000.00, 'ILS', '2026-05-10', 'Pending', 0.00, 0.00, NULL, 70000.00, '2027-02-28');


--
-- TOC entry 5097 (class 0 OID 16834)
-- Dependencies: 229
-- Data for Name: projectactivity; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.projectactivity VALUES (1, 1, 3, 'Initial Site Visit', 'Site Visit', '2026-02-05', 'Visit to inspect the school roof', 'Completed', 'Ahmad Ali', 'The roof area is suitable for solar panels', 'Proceed with technical design', NULL, 'files/site_visit_1.pdf', NULL, NULL);
INSERT INTO public.projectactivity VALUES (2, 2, 3, 'Technical Assessment', 'Assessment', '2026-03-05', 'Technical evaluation of the hospital', 'Completed', NULL, NULL, 'Continue with the proposed design', 'Suitable', 'files/assessment_2.pdf', NULL, NULL);
INSERT INTO public.projectactivity VALUES (3, 3, 5, 'Installation Progress', 'Progress', '2026-04-15', 'Monitoring solar installation progress', 'In Progress', NULL, NULL, 'Continue monitoring implementation', NULL, 'files/progress_3.pdf', 100.00, 40.00);
INSERT INTO public.projectactivity VALUES (4, 4, 2, 'School Site Inspection', 'Site Visit', '2026-05-10', 'Inspection of the school location', 'Completed', 'Sara Omar', 'The location is suitable for the project', 'Prepare the technical assessment', NULL, 'files/site_visit_4.pdf', NULL, NULL);
INSERT INTO public.projectactivity VALUES (5, 5, 5, 'Community Project Progress', 'Progress', '2026-06-20', 'Monitoring project preparation', 'In Progress', NULL, NULL, 'Continue project preparation', NULL, 'files/progress_5.pdf', 50.00, 20.00);
INSERT INTO public.projectactivity VALUES (6, 1, 1, 'Final Project Handover', 'Handover', '2026-07-15', 'Final handover of the solar school project', 'Completed', NULL, NULL, NULL, NULL, NULL, NULL, NULL);


--
-- TOC entry 5099 (class 0 OID 16847)
-- Dependencies: 231
-- Data for Name: projectbeneficiaries; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.projectbeneficiaries VALUES (1, 1);
INSERT INTO public.projectbeneficiaries VALUES (2, 2);
INSERT INTO public.projectbeneficiaries VALUES (3, 3);
INSERT INTO public.projectbeneficiaries VALUES (4, 1);
INSERT INTO public.projectbeneficiaries VALUES (5, 3);


--
-- TOC entry 5100 (class 0 OID 16852)
-- Dependencies: 232
-- Data for Name: tender; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.tender VALUES (2, 2, 'TEN-1002', 'Hospital Solar Installation', '2026-03-01', '2026-03-10', '2026-03-20', '2026-04-01', '2026-04-05', NULL, 'Newspaper', 'Under Evaluation', 'files/tender_2.pdf', NULL, NULL, NULL);
INSERT INTO public.tender VALUES (3, 3, 'TEN-1003', 'Municipality Solar Installation', '2026-04-01', '2026-04-10', NULL, '2026-05-01', NULL, NULL, 'Website', 'Published', 'files/tender_3.pdf', NULL, NULL, NULL);
INSERT INTO public.tender VALUES (4, 4, 'TEN-1004', 'School Energy System', '2026-05-01', NULL, NULL, NULL, NULL, NULL, 'Direct Invitation', 'Preparation', 'files/tender_4.pdf', NULL, NULL, NULL);
INSERT INTO public.tender VALUES (5, 5, 'TEN-1005', 'Community Solar Installation', '2026-06-01', NULL, NULL, NULL, NULL, NULL, 'Website', 'Preparation', 'files/tender_5.pdf', NULL, NULL, NULL);
INSERT INTO public.tender VALUES (1, 1, 'TEN-1001', 'Solar School Installation', '2026-02-01', '2026-02-10', '2026-02-20', '2026-03-01', '2026-03-05', '2026-03-10', 'Website', 'Awarded', 'files/tender_1.pdf', 48000.00, '2026-03-15', NULL);


--
-- TOC entry 5102 (class 0 OID 16861)
-- Dependencies: 234
-- Data for Name: tenderoffer; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.tenderoffer VALUES (1, 1, 5, 48000.00, 'ILS', '2026-02-25', 'Selected', 'Passed', 'Accepted', 'Good technical and financial offer', 'Selected by committee', true);
INSERT INTO public.tenderoffer VALUES (2, 1, 6, 46000.00, 'ILS', '2026-02-26', 'Rejected', 'Passed', 'Accepted', 'Lower price but less suitable schedule', 'Not selected', false);
INSERT INTO public.tenderoffer VALUES (3, 2, 6, 78000.00, 'ILS', '2026-03-25', 'Under Evaluation', 'Under Review', 'Pending', 'Technical evaluation in progress', NULL, false);
INSERT INTO public.tenderoffer VALUES (4, 2, 7, 82000.00, 'ILS', '2026-03-26', 'Under Evaluation', 'Under Review', 'Pending', 'Financial evaluation pending', NULL, false);
INSERT INTO public.tenderoffer VALUES (5, 3, 5, 59000.00, 'ILS', '2026-04-25', 'Submitted', 'Pending', 'Pending', 'Offer received', NULL, false);
INSERT INTO public.tenderoffer VALUES (6, 4, 7, 44000.00, 'ILS', '2026-05-25', 'Submitted', 'Pending', 'Pending', 'Offer received', NULL, false);
INSERT INTO public.tenderoffer VALUES (7, 5, 6, 68000.00, 'ILS', '2026-06-25', 'Submitted', 'Pending', 'Pending', 'Offer received', NULL, false);


--
-- TOC entry 5109 (class 0 OID 0)
-- Dependencies: 220
-- Name: app_user_userid_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.app_user_userid_seq', 5, true);


--
-- TOC entry 5110 (class 0 OID 0)
-- Dependencies: 222
-- Name: conceptnote_conceptnoteid_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.conceptnote_conceptnoteid_seq', 5, true);


--
-- TOC entry 5111 (class 0 OID 0)
-- Dependencies: 224
-- Name: funding_fundingid_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.funding_fundingid_seq', 5, true);


--
-- TOC entry 5112 (class 0 OID 0)
-- Dependencies: 226
-- Name: organization_orgid_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.organization_orgid_seq', 7, true);


--
-- TOC entry 5113 (class 0 OID 0)
-- Dependencies: 228
-- Name: project_projectid_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.project_projectid_seq', 5, true);


--
-- TOC entry 5114 (class 0 OID 0)
-- Dependencies: 230
-- Name: projectactivity_activityid_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.projectactivity_activityid_seq', 6, true);


--
-- TOC entry 5115 (class 0 OID 0)
-- Dependencies: 233
-- Name: tender_tenderid_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.tender_tenderid_seq', 5, true);


--
-- TOC entry 5116 (class 0 OID 0)
-- Dependencies: 235
-- Name: tenderoffer_offerid_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.tenderoffer_offerid_seq', 7, true);


-- Completed on 2026-12-07 15:00:37

--
-- PostgreSQL database dump complete
--

\unrestrict KsD8wTISpRVdieHqeD8BnMDpRpMmmhqbcfuYXSMyUobQhRHFZtRVhZczDyVDyQG

