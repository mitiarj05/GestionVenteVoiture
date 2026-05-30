--
-- PostgreSQL database dump
--

-- Dumped from database version 16.8
-- Dumped by pg_dump version 16.8

-- Started on 2025-07-20 15:19:23

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- TOC entry 219 (class 1255 OID 24606)
-- Name: update_stock(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.update_stock() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
BEGIN
    UPDATE voiture 
    SET nombre = nombre - NEW.qte 
    WHERE idvoit = NEW.ldvoit;
    RETURN NEW;
END;
$$;


ALTER FUNCTION public.update_stock() OWNER TO postgres;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- TOC entry 217 (class 1259 OID 24587)
-- Name: achat; Type: TABLE; Schema: public; Owner: mitiarj
--

CREATE TABLE public.achat (
    numachat character varying(20) NOT NULL,
    idcli character varying(20),
    ldvoit character varying(20),
    date date NOT NULL,
    qte integer NOT NULL
);


ALTER TABLE public.achat OWNER TO mitiarj;

--
-- TOC entry 215 (class 1259 OID 24577)
-- Name: client; Type: TABLE; Schema: public; Owner: mitiarj
--

CREATE TABLE public.client (
    idcli character varying(20) NOT NULL,
    nom character varying(100) NOT NULL,
    mail character varying(100)
);


ALTER TABLE public.client OWNER TO mitiarj;

--
-- TOC entry 218 (class 1259 OID 24608)
-- Name: utilisateur; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.utilisateur (
    id_utilisateur character varying(20) NOT NULL,
    nom character varying(100) NOT NULL,
    email character varying(100) NOT NULL,
    mot_de_passe character varying(255) NOT NULL,
    role character varying(20) DEFAULT 'vendeur'::character varying
);


ALTER TABLE public.utilisateur OWNER TO postgres;

--
-- TOC entry 216 (class 1259 OID 24582)
-- Name: voiture; Type: TABLE; Schema: public; Owner: mitiarj
--

CREATE TABLE public.voiture (
    idvoit character varying(20) NOT NULL,
    design character varying(100) NOT NULL,
    prix integer NOT NULL,
    nombre integer NOT NULL
);


ALTER TABLE public.voiture OWNER TO mitiarj;

--
-- TOC entry 4804 (class 0 OID 24587)
-- Dependencies: 217
-- Data for Name: achat; Type: TABLE DATA; Schema: public; Owner: mitiarj
--

COPY public.achat (numachat, idcli, ldvoit, date, qte) FROM stdin;
ACH002	3110	225TBV	2025-07-20	1
\.


--
-- TOC entry 4802 (class 0 OID 24577)
-- Dependencies: 215
-- Data for Name: client; Type: TABLE DATA; Schema: public; Owner: mitiarj
--

COPY public.client (idcli, nom, mail) FROM stdin;
3118	RAJEMISON Mitia	mitiarj05@gmail.com
3110	Mendrika Nomentsoa	nomentsoamendrika89@gmail.com
\.


--
-- TOC entry 4805 (class 0 OID 24608)
-- Dependencies: 218
-- Data for Name: utilisateur; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.utilisateur (id_utilisateur, nom, email, mot_de_passe, role) FROM stdin;
\.


--
-- TOC entry 4803 (class 0 OID 24582)
-- Dependencies: 216
-- Data for Name: voiture; Type: TABLE DATA; Schema: public; Owner: mitiarj
--

COPY public.voiture (idvoit, design, prix, nombre) FROM stdin;
112TBE	TOYOTA	50	5
225TBV	TESLA	400000	1
\.


--
-- TOC entry 4652 (class 2606 OID 24591)
-- Name: achat achat_pkey; Type: CONSTRAINT; Schema: public; Owner: mitiarj
--

ALTER TABLE ONLY public.achat
    ADD CONSTRAINT achat_pkey PRIMARY KEY (numachat);


--
-- TOC entry 4648 (class 2606 OID 24581)
-- Name: client client_pkey; Type: CONSTRAINT; Schema: public; Owner: mitiarj
--

ALTER TABLE ONLY public.client
    ADD CONSTRAINT client_pkey PRIMARY KEY (idcli);


--
-- TOC entry 4654 (class 2606 OID 24615)
-- Name: utilisateur utilisateur_email_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.utilisateur
    ADD CONSTRAINT utilisateur_email_key UNIQUE (email);


--
-- TOC entry 4656 (class 2606 OID 24613)
-- Name: utilisateur utilisateur_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.utilisateur
    ADD CONSTRAINT utilisateur_pkey PRIMARY KEY (id_utilisateur);


--
-- TOC entry 4650 (class 2606 OID 24586)
-- Name: voiture voiture_pkey; Type: CONSTRAINT; Schema: public; Owner: mitiarj
--

ALTER TABLE ONLY public.voiture
    ADD CONSTRAINT voiture_pkey PRIMARY KEY (idvoit);


--
-- TOC entry 4657 (class 2606 OID 24592)
-- Name: achat achat_idclf_fkey; Type: FK CONSTRAINT; Schema: public; Owner: mitiarj
--

ALTER TABLE ONLY public.achat
    ADD CONSTRAINT achat_idclf_fkey FOREIGN KEY (idcli) REFERENCES public.client(idcli);


--
-- TOC entry 4658 (class 2606 OID 24597)
-- Name: achat achat_ldvolf_fkey; Type: FK CONSTRAINT; Schema: public; Owner: mitiarj
--

ALTER TABLE ONLY public.achat
    ADD CONSTRAINT achat_ldvolf_fkey FOREIGN KEY (ldvoit) REFERENCES public.voiture(idvoit);


-- Completed on 2025-07-20 15:19:24

--
-- PostgreSQL database dump complete
--

