-- A near-real operational plan for poi, for a migrated poi database. Plan
-- 2026-2030 with four objectives: following up beneficiaries, and three built
-- over generic tasks, one task per unit of each activity's target. Tasks are
-- carried out between February and December 2026 by the 20 field agents in
-- staff's realistic dataset. Completion is worked out at the end the way the
-- plan keeps it.
--
-- Follow-up task i is the visit to beneficiary i (DNI 41000000 + 73517 i) at
-- their plot, and stands where sgt's realistic dataset leaves its field sheets:
-- completed by the approved one, delivered by the one waiting for review, or
-- pending when it was not visited or its only sheet was rejected.
BEGIN;

INSERT INTO plans (id, code, name, description)
VALUES (
    gen_random_uuid(),
    '2026-2030',
    'Plan de desarrollo productivo rural 2026-2030',
    'Elevar los ingresos de los pequeños productores mediante asistencia técnica, insumos agrícolas y organizaciones de productores fortalecidas, y dar seguimiento a cada beneficiario con un predio registrado'
)
ON CONFLICT DO NOTHING;

WITH objective_rows (suffix, name, description) AS (
    VALUES
        ('01', 'Dar seguimiento a los beneficiarios', 'Visitar a cada beneficiario con un predio registrado para verificar su producción'),
        ('02', 'Fortalecer las capacidades técnicas de los productores', 'Capacitar a los productores en manejo de cultivos y acompañarlos en sus propios predios'),
        ('03', 'Entregar insumos agrícolas', 'Proveer semilla certificada, abono orgánico y equipos de riego a los productores'),
        ('04', 'Fortalecer las organizaciones de productores', 'Apoyar a las asociaciones de productores para organizarse, planificar sus negocios y acceder a mercados locales')
)
INSERT INTO objectives (id, plan_id, code, name, description)
SELECT gen_random_uuid(), plan.id, plan.code || '-' || o.suffix, o.name, o.description
FROM plans plan, objective_rows o
WHERE plan.code = '2026-2030'
ON CONFLICT DO NOTHING;

WITH activity_rows (objective, suffix, name, description, unit, target) AS (
    VALUES
        ('01', '01', 'Visitas de seguimiento a predios', 'Una visita de campo a cada beneficiario en su predio registrado', 'visitas', 120),
        ('02', '01', 'Talleres de manejo de cultivos', 'Talleres sobre preparación de suelos, control de plagas y cosecha para grupos de productores', 'talleres', 24),
        ('02', '02', 'Visitas de asistencia técnica', 'Visitas a los predios para asesorar a los productores en sus cultivos', 'visitas', 180),
        ('02', '03', 'Sesiones de escuelas de campo', 'Sesiones prácticas en parcelas demostrativas', 'sesiones', 36),
        ('03', '01', 'Entregas de kits de semilla certificada', 'Un kit de semilla certificada entregado a un productor', 'kits', 150),
        ('03', '02', 'Entregas de abono orgánico', 'Abono orgánico entregado a un grupo de productores', 'entregas', 60),
        ('03', '03', 'Instalaciones de riego por goteo', 'Un módulo de riego por goteo instalado en el predio de un productor', 'instalaciones', 40),
        ('04', '01', 'Asambleas de asociaciones de productores', 'Asambleas generales de las asociaciones de productores', 'asambleas', 12),
        ('04', '02', 'Planes de negocio elaborados', 'Un plan de negocio elaborado con una asociación de productores', 'planes de negocio', 10),
        ('04', '03', 'Ferias de mercado local', 'Ferias donde las asociaciones de productores venden a compradores locales', 'ferias', 6)
)
INSERT INTO activities (id, objective_id, code, name, description, measurement_unit, target)
SELECT gen_random_uuid(), objective.id, objective.code || '-' || a.suffix, a.name, a.description, a.unit, a.target
FROM activity_rows a
JOIN objectives objective ON objective.code = '2026-2030-' || a.objective
ON CONFLICT DO NOTHING;

-- The follow-up visits, worked out as sgt's realistic dataset works out their
-- field sheets.
WITH agents (ids) AS (
    VALUES (ARRAY[
        '986010b9-b3dc-4fa5-b033-8a74ad4163c6', 'f46347f6-0ff7-4952-921f-3850b3bddaf9', '6eac5c04-3a89-45c3-badc-dcdf6d2436fa',
        '2144d438-ab7d-446c-9379-576c747ddfd1', '5ac1b2e3-2ff2-465e-b8c5-623d34783857', '275f6444-ed99-44a6-974f-d34e21bd69c5',
        '5741f6d1-de2a-4854-ba46-8386b7468786', 'ffff70ae-bffb-4261-9970-d87b945524ff', 'bb53de28-f1f0-4b60-8b3a-434722091e53',
        'e48d82bd-6c2d-41a1-81a3-4f8767fc9ebe', '0f22b388-b6ea-402a-a566-af4daadb0e6a', 'c8566423-5a88-4a92-877c-7e7ca8f76d6c',
        'dc5a2426-fdc0-47a7-a279-3e3b3ae8fca9', 'c00a342b-0005-4861-9ff3-9eab0a6b2d1a', '0a9591e2-1080-4557-a045-cff07e1469d6',
        '8d54d053-87c3-4592-adf6-7636dc2edf49', '136d3ec5-94d2-4109-8a2e-6d99115ca51c', '36b58879-51eb-494b-b700-3b4efe75e052',
        '935e61b8-fe26-4319-a389-83fe7a56f056', '42cd17d2-02cd-4131-a732-cdc70737f533'
    ]::uuid[])
),
visit AS (
    SELECT i, (7 * i) % 20 AS state, DATE '2026-03-02' + (i - 1) * 260 / 119 AS base
    FROM generate_series(1, 120) AS i
),
sheet AS (
    SELECT
        i,
        1 AS attempt,
        CASE
            WHEN state IN (7, 8) THEN DATE '2026-11-12' + i % 18
            WHEN state = 11 THEN DATE '2026-11-03' + i % 8
            ELSE base
        END AS submitted_on,
        CASE
            WHEN state <= 6 OR state = 13 THEN 'APPROVED'
            WHEN state IN (7, 8) THEN 'DELIVERED'
            ELSE 'REJECTED'
        END AS status
    FROM visit
    WHERE state <= 13
    UNION ALL
    SELECT
        i,
        2,
        CASE WHEN state = 11 THEN DATE '2026-11-03' + i % 8 + 9 ELSE base + 8 END,
        CASE WHEN state IN (9, 10) THEN 'APPROVED' ELSE 'DELIVERED' END
    FROM visit
    WHERE state IN (9, 10, 11)
),
delivery AS (
    SELECT DISTINCT ON (i)
        i,
        md5('realistic-sheet-' || i || '-' || attempt)::uuid AS submission_id,
        submitted_on,
        CASE status WHEN 'APPROVED' THEN 'COMPLETED' ELSE 'DELIVERED' END AS task_status
    FROM sheet
    WHERE status IN ('APPROVED', 'DELIVERED')
    ORDER BY i, attempt DESC
)
INSERT INTO tasks (
    id, activity_id, code, description, kind, status, submission_id, execution_date,
    beneficiary_document_type, beneficiary_document_number, responsible_id
)
SELECT
    gen_random_uuid(),
    a.id,
    a.code || '-' || lpad(v.i::text, 4, '0'),
    'Visita de seguimiento al beneficiario en su predio registrado',
    'BENEFICIARY_FOLLOW_UP',
    coalesce(d.task_status, 'PENDING'),
    d.submission_id,
    d.submitted_on,
    'DNI',
    (41000000 + 73517 * v.i)::text,
    agents.ids[1 + (v.i - 1) % 20]
FROM visit v
CROSS JOIN agents
JOIN activities a ON a.code = '2026-2030-01-01'
LEFT JOIN delivery d ON d.i = v.i
ON CONFLICT DO NOTHING;

-- Each other activity's tasks: the first `done` share confirmed, the next
-- `review` share delivered and waiting for review, the rest pending. Confirmed
-- ones are spread from the activity's start to late November, the ones in
-- review over the last three weeks.
WITH agents (ids) AS (
    VALUES (ARRAY[
        '986010b9-b3dc-4fa5-b033-8a74ad4163c6', 'f46347f6-0ff7-4952-921f-3850b3bddaf9', '6eac5c04-3a89-45c3-badc-dcdf6d2436fa',
        '2144d438-ab7d-446c-9379-576c747ddfd1', '5ac1b2e3-2ff2-465e-b8c5-623d34783857', '275f6444-ed99-44a6-974f-d34e21bd69c5',
        '5741f6d1-de2a-4854-ba46-8386b7468786', 'ffff70ae-bffb-4261-9970-d87b945524ff', 'bb53de28-f1f0-4b60-8b3a-434722091e53',
        'e48d82bd-6c2d-41a1-81a3-4f8767fc9ebe', '0f22b388-b6ea-402a-a566-af4daadb0e6a', 'c8566423-5a88-4a92-877c-7e7ca8f76d6c',
        'dc5a2426-fdc0-47a7-a279-3e3b3ae8fca9', 'c00a342b-0005-4861-9ff3-9eab0a6b2d1a', '0a9591e2-1080-4557-a045-cff07e1469d6',
        '8d54d053-87c3-4592-adf6-7636dc2edf49', '136d3ec5-94d2-4109-8a2e-6d99115ca51c', '36b58879-51eb-494b-b700-3b4efe75e052',
        '935e61b8-fe26-4319-a389-83fe7a56f056', '42cd17d2-02cd-4131-a732-cdc70737f533'
    ]::uuid[])
),
districts (names) AS (
    VALUES (ARRAY[
        'Abancay', 'Andahuaylas', 'Talavera', 'Carmen Alto', 'Los Baños del Inca', 'San Jerónimo',
        'Amarilis', 'El Tambo', 'Cajamarca', 'Juliaca', 'La Banda de Shilcayo', 'Huaraz'
    ])
),
progress (code, done, review, starts, task) AS (
    VALUES
        ('2026-2030-02-01', 0.62, 0.08, DATE '2026-02-09', 'Taller de manejo de cultivos en %s'),
        ('2026-2030-02-02', 0.48, 0.07, DATE '2026-02-16', 'Visita de asistencia técnica a productores en %s'),
        ('2026-2030-02-03', 0.33, 0.11, DATE '2026-04-06', 'Sesión de escuela de campo en %s'),
        ('2026-2030-03-01', 0.71, 0.05, DATE '2026-03-02', 'Entrega de kit de semilla certificada a un productor en %s'),
        ('2026-2030-03-02', 0.55, 0.10, DATE '2026-03-16', 'Entrega de abono orgánico a un grupo de productores en %s'),
        ('2026-2030-03-03', 0.20, 0.10, DATE '2026-05-04', 'Instalación de módulo de riego por goteo en %s'),
        ('2026-2030-04-01', 1.00, 0.00, DATE '2026-02-02', 'Asamblea general de la asociación de productores de %s'),
        ('2026-2030-04-02', 0.40, 0.20, DATE '2026-06-01', 'Plan de negocio elaborado con la asociación de productores de %s'),
        ('2026-2030-04-03', 0.50, 0.00, DATE '2026-04-20', 'Feria de mercado local en %s')
),
planned AS (
    SELECT
        a.id AS activity_id,
        a.code || '-' || lpad(n::text, 4, '0') AS code,
        n,
        round(a.target * p.done)::int AS done_count,
        round(a.target * p.review)::int AS review_count,
        p.starts,
        p.task
    FROM activities a
    JOIN progress p ON p.code = a.code
    CROSS JOIN LATERAL generate_series(1, a.target::int) AS n
),
staged AS (
    SELECT
        planned.*,
        CASE
            WHEN n <= done_count THEN 'COMPLETED'
            WHEN n <= done_count + review_count THEN 'DELIVERED'
            ELSE 'PENDING'
        END AS status
    FROM planned
)
INSERT INTO tasks (id, activity_id, code, description, kind, status, submission_id, execution_date, responsible_id)
SELECT
    gen_random_uuid(),
    s.activity_id,
    s.code,
    format(s.task, districts.names[1 + abs(hashtext(s.code || 'district')) % array_length(districts.names, 1)]),
    'GENERIC',
    s.status,
    CASE WHEN s.status = 'PENDING' THEN NULL ELSE gen_random_uuid() END,
    CASE s.status
        WHEN 'COMPLETED' THEN s.starts
            + floor((s.n - 1)::numeric * (DATE '2026-11-20' - s.starts) / greatest(s.done_count, 1))::int
            + abs(hashtext(s.code || 'day')) % 3
        WHEN 'DELIVERED' THEN DATE '2026-11-12'
            + floor((s.n - s.done_count - 1)::numeric * 19 / greatest(s.review_count, 1))::int
    END,
    agents.ids[1 + abs(hashtext(s.code || 'agent')) % array_length(agents.ids, 1)]
FROM staged s, agents, districts
ON CONFLICT DO NOTHING;

-- Completion, kept the way the plan keeps it: an activity is complete once it
-- has tasks and all are completed, an objective once all its activities are,
-- and the plan once all its objectives are.
INSERT INTO activity_open_tasks (activity_id, task_id)
SELECT activity_id, id FROM tasks WHERE status <> 'COMPLETED'
ON CONFLICT DO NOTHING;

UPDATE activities a
SET has_tasks = EXISTS (SELECT 1 FROM tasks t WHERE t.activity_id = a.id);

UPDATE activities a
SET completed = a.has_tasks
    AND NOT EXISTS (SELECT 1 FROM activity_open_tasks o WHERE o.activity_id = a.id);

UPDATE objectives o
SET completed = EXISTS (SELECT 1 FROM activities a WHERE a.objective_id = o.id)
    AND NOT EXISTS (SELECT 1 FROM activities a WHERE a.objective_id = o.id AND NOT a.completed);

UPDATE plans p
SET completed = EXISTS (SELECT 1 FROM objectives o WHERE o.plan_id = p.id)
    AND NOT EXISTS (SELECT 1 FROM objectives o WHERE o.plan_id = p.id AND NOT o.completed);

COMMIT;
