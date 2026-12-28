
-- ============================================================
-- CRISISGRID
-- V1: Baseline Database Schema
-- ============================================================

-- ------------------------------------------------------------
-- 1. INCIDENTS
-- ------------------------------------------------------------

CREATE TABLE incidents (
                           id UUID NOT NULL,
                           created_at TIMESTAMP(6) WITH TIME ZONE NOT NULL,
                           updated_at TIMESTAMP(6) WITH TIME ZONE NOT NULL,
                           description VARCHAR(5000) NOT NULL,
                           latitude DOUBLE PRECISION,
                           longitude DOUBLE PRECISION,
                           people_affected INTEGER,
                           status VARCHAR(255) NOT NULL,
                           incident_type VARCHAR(255),

                           CONSTRAINT incidents_pkey PRIMARY KEY (id),

                           CONSTRAINT incidents_status_check
                               CHECK (status IN (
                                                 'REPORTED',
                                                 'TRIAGED',
                                                 'ASSIGNING',
                                                 'ASSIGNED',
                                                 'DISPATCHED',
                                                 'EN_ROUTE',
                                                 'ON_SCENE',
                                                 'RESOLVED',
                                                 'CLOSED'
                                   )),

                           CONSTRAINT incidents_incident_type_check
                               CHECK (
                                   incident_type IS NULL OR
                                   incident_type IN (
                                                     'FIRE',
                                                     'ACCIDENT',
                                                     'MEDICAL',
                                                     'FLOOD',
                                                     'EARTHQUAKE',
                                                     'SECURITY'
                                       )
                                   )
);


-- ------------------------------------------------------------
-- 2. RESOURCES
-- ------------------------------------------------------------

CREATE TABLE resources (
                           id UUID NOT NULL,
                           created_at TIMESTAMP(6) WITH TIME ZONE NOT NULL,
                           updated_at TIMESTAMP(6) WITH TIME ZONE NOT NULL,
                           latitude DOUBLE PRECISION NOT NULL,
                           longitude DOUBLE PRECISION NOT NULL,
                           name VARCHAR(100) NOT NULL,
                           status VARCHAR(255) NOT NULL,
                           type VARCHAR(255) NOT NULL,

                           CONSTRAINT resources_pkey PRIMARY KEY (id),

                           CONSTRAINT resources_status_check
                               CHECK (status IN (
                                                 'AVAILABLE',
                                                 'RESERVED',
                                                 'ASSIGNED',
                                                 'EN_ROUTE',
                                                 'ON_SCENE',
                                                 'BUSY',
                                                 'MAINTENANCE',
                                                 'OFFLINE'
                                   )),

                           CONSTRAINT resources_type_check
                               CHECK (type IN (
                                               'AMBULANCE',
                                               'FIRE_TRUCK',
                                               'POLICE_VEHICLE',
                                               'MEDICAL_TEAM',
                                               'FIREFIGHTER',
                                               'POLICE_OFFICER',
                                               'RESCUE_TEAM'
                                   ))
);


-- ------------------------------------------------------------
-- 3. RESPONDERS
-- ------------------------------------------------------------

CREATE TABLE responders (
                            id UUID NOT NULL,
                            contact_number VARCHAR(16) NOT NULL,
                            created_at TIMESTAMP(6) WITH TIME ZONE NOT NULL,
                            name VARCHAR(100) NOT NULL,
                            status VARCHAR(255) NOT NULL,
                            type VARCHAR(255) NOT NULL,
                            updated_at TIMESTAMP(6) WITH TIME ZONE NOT NULL,

                            CONSTRAINT responders_pkey PRIMARY KEY (id),

                            CONSTRAINT responders_status_check
                                CHECK (status IN (
                                                  'AVAILABLE',
                                                  'ASSIGNED',
                                                  'ON_DUTY',
                                                  'BUSY',
                                                  'OFF_DUTY',
                                                  'ON_LEAVE',
                                                  'UNAVAILABLE'
                                    )),

                            CONSTRAINT responders_type_check
                                CHECK (type IN (
                                                'PARAMEDIC',
                                                'DOCTOR',
                                                'NURSE',
                                                'FIREFIGHTER',
                                                'POLICE_OFFICER',
                                                'RESCUE_SPECIALIST',
                                                'EMERGENCY_DRIVER'
                                    ))
);


-- ------------------------------------------------------------
-- 4. HOSPITALS
-- ------------------------------------------------------------

CREATE TABLE hospitals (
                           id UUID NOT NULL,
                           address VARCHAR(300) NOT NULL,
                           available_beds INTEGER NOT NULL,
                           available_emergency_beds INTEGER NOT NULL,
                           contact_number VARCHAR(16) NOT NULL,
                           created_at TIMESTAMP(6) WITH TIME ZONE NOT NULL,
                           emergency_beds INTEGER NOT NULL,
                           latitude DOUBLE PRECISION NOT NULL,
                           longitude DOUBLE PRECISION NOT NULL,
                           name VARCHAR(150) NOT NULL,
                           status VARCHAR(255) NOT NULL,
                           total_beds INTEGER NOT NULL,
                           updated_at TIMESTAMP(6) WITH TIME ZONE NOT NULL,

                           CONSTRAINT hospitals_pkey PRIMARY KEY (id),

                           CONSTRAINT hospitals_status_check
                               CHECK (status IN (
                                                 'AVAILABLE',
                                                 'FULL',
                                                 'TEMPORARILY_UNAVAILABLE'
                                   ))
);


-- ------------------------------------------------------------
-- 5. DISPATCH ASSIGNMENTS
-- ------------------------------------------------------------

CREATE TABLE dispatch_assignments (
                                      id UUID NOT NULL,
                                      assigned_at TIMESTAMP(6) WITH TIME ZONE NOT NULL,
                                      cancelled_at TIMESTAMP(6) WITH TIME ZONE,
                                      completed_at TIMESTAMP(6) WITH TIME ZONE,
                                      dispatched_at TIMESTAMP(6) WITH TIME ZONE,
                                      incident_id UUID NOT NULL,
                                      resource_id UUID NOT NULL,
                                      responder_id UUID NOT NULL,
                                      status VARCHAR(255) NOT NULL,
                                      updated_at TIMESTAMP(6) WITH TIME ZONE NOT NULL,

                                      CONSTRAINT dispatch_assignments_pkey PRIMARY KEY (id),

                                      CONSTRAINT dispatch_assignments_status_check
                                          CHECK (status IN (
                                                            'ASSIGNED',
                                                            'DISPATCHED',
                                                            'EN_ROUTE',
                                                            'ON_SCENE',
                                                            'COMPLETED',
                                                            'CANCELLED'
                                              ))
);


-- ------------------------------------------------------------
-- 6. DUPLICATE ASSESSMENTS
-- ------------------------------------------------------------

CREATE TABLE duplicate_assessments (
                                       id UUID NOT NULL,
                                       assessed_at TIMESTAMP(6) WITH TIME ZONE NOT NULL,
                                       geographic_similarity DOUBLE PRECISION NOT NULL,
                                       original_incident_id UUID NOT NULL,
                                       overall_similarity DOUBLE PRECISION NOT NULL,
                                       reviewed_at TIMESTAMP(6) WITH TIME ZONE,
                                       status VARCHAR(255) NOT NULL,
                                       suspected_duplicate_incident_id UUID NOT NULL,
                                       text_similarity DOUBLE PRECISION NOT NULL,
                                       time_similarity DOUBLE PRECISION NOT NULL,

                                       CONSTRAINT duplicate_assessments_pkey PRIMARY KEY (id),

                                       CONSTRAINT duplicate_assessments_status_check
                                           CHECK (status IN (
                                                             'POSSIBLE',
                                                             'LIKELY',
                                                             'CONFIRMED',
                                                             'REJECTED'
                                               ))
);


-- ------------------------------------------------------------
-- 7. INCIDENT ANALYSES
-- ------------------------------------------------------------

CREATE TABLE incident_analyses (
                                   id UUID NOT NULL,
                                   analyzed_at TIMESTAMP(6) WITH TIME ZONE NOT NULL,
                                   confidence_score DOUBLE PRECISION NOT NULL,
                                   estimated_affected_people INTEGER,
                                   incident_id UUID NOT NULL,
                                   reasoning TEXT,
                                   suggested_incident_type VARCHAR(255) NOT NULL,
                                   suggested_infrastructure_risk VARCHAR(255) NOT NULL,
                                   suggested_severity VARCHAR(255) NOT NULL,
                                   summary TEXT NOT NULL,

                                   CONSTRAINT incident_analyses_pkey PRIMARY KEY (id),

                                   CONSTRAINT incident_analyses_suggested_incident_type_check
                                       CHECK (suggested_incident_type IN (
                                                                          'FIRE',
                                                                          'ACCIDENT',
                                                                          'MEDICAL',
                                                                          'FLOOD',
                                                                          'EARTHQUAKE',
                                                                          'SECURITY'
                                           )),

                                   CONSTRAINT incident_analyses_suggested_infrastructure_risk_check
                                       CHECK (suggested_infrastructure_risk IN (
                                                                                'LOW',
                                                                                'MODERATE',
                                                                                'HIGH',
                                                                                'EXTREME'
                                           )),

                                   CONSTRAINT incident_analyses_suggested_severity_check
                                       CHECK (suggested_severity IN (
                                                                     'MINOR',
                                                                     'MODERATE',
                                                                     'MAJOR',
                                                                     'SEVERE',
                                                                     'EXTREME'
                                           ))
);


-- ------------------------------------------------------------
-- 8. INCIDENT ANALYSIS REPORTED FACTS
-- ------------------------------------------------------------

CREATE TABLE incident_analysis_reported_facts (
                                                  analysis_id UUID NOT NULL,
                                                  fact TEXT NOT NULL,

                                                  CONSTRAINT fk36gei2w2a533m1ltvt1e2abwm
                                                      FOREIGN KEY (analysis_id)
                                                          REFERENCES incident_analyses (id)
);


-- ------------------------------------------------------------
-- 9. INCIDENT ANALYSIS INFERRED DETAILS
-- ------------------------------------------------------------

CREATE TABLE incident_analysis_inferred_details (
                                                    analysis_id UUID NOT NULL,
                                                    detail TEXT NOT NULL,

                                                    CONSTRAINT fkafkuwjh2ugkcj1w8d6rwj9ynk
                                                        FOREIGN KEY (analysis_id)
                                                            REFERENCES incident_analyses (id)
);


-- ------------------------------------------------------------
-- 10. INCIDENT ANALYSIS MISSING INFORMATION
-- ------------------------------------------------------------

CREATE TABLE incident_analysis_missing_information (
                                                       analysis_id UUID NOT NULL,
                                                       information TEXT NOT NULL,

                                                       CONSTRAINT fknjwhm1y4f7fttt96hlf4dk980
                                                           FOREIGN KEY (analysis_id)
                                                               REFERENCES incident_analyses (id)
);
