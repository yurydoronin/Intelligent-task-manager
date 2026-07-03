-- Таблица для Task
CREATE TABLE tasks
(
    id           UUID PRIMARY KEY,
    name         VARCHAR(100)             NOT NULL,
    description  VARCHAR(255),
    priority     VARCHAR(20)              NOT NULL,
    status       VARCHAR(20)              NOT NULL,
    created_at   TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    deadline     TIMESTAMP WITH TIME ZONE,
    completed_at TIMESTAMP WITH TIME ZONE
);

-- базовые
CREATE INDEX idx_task_priority ON tasks (priority);
CREATE INDEX idx_task_deadline ON tasks (deadline);

-- комбинированный (покрывает status, priority, deadline)
CREATE INDEX idx_task_status_priority_deadline
    ON tasks (status, priority, deadline);

-- partial (активные задачи), ускоряет поиск: просроченные, ближайшие задачи, LLM summary
CREATE INDEX idx_task_active
    ON tasks (deadline) WHERE status IN ('WAIT', 'WORK');

-- полнотекстовый поиск
CREATE INDEX idx_task_search
    ON tasks
    USING GIN (to_tsvector('simple', name || ' ' || coalesce (description, '')));
