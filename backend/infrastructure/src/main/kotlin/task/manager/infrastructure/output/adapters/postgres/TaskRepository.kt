package task.manager.infrastructure.output.adapters.postgres

import org.springframework.stereotype.Repository
import task.manager.application.ports.output.persistence.DeleteTaskRepositoryPort
import task.manager.application.ports.output.persistence.LoadTaskRepositoryPort
import task.manager.application.ports.output.persistence.SaveTaskRepositoryPort
import task.manager.domain.model.task.*
import task.manager.infrastructure.output.adapters.postgres.entities.TaskEntity

@Repository
class TaskRepository(
    private val repo: TaskJpaRepository
) : LoadTaskRepositoryPort,
    SaveTaskRepositoryPort,
    DeleteTaskRepositoryPort {

    override fun save(task: Task) {
        repo.save(task.toEntity())
    }

    override fun delete(task: Task) {
        repo.delete(task.toEntity())
    }

    override fun findById(id: TaskId): Task? =
        repo.findById(id.id)
            .orElse(null)
            ?.toDomain()
}

private fun Task.toEntity() =
    TaskEntity.of(
        id = id.id,
        name = name.value,
        description = description,
        priority = priority.name,
        status = status.name,
        createdAt = createdAt,
        deadline = deadline,
        completedAt = completedAt
    )

private fun TaskEntity.toDomain() =
    Task.restore(
        id = TaskId(id),
        name = Name.with(name),
        description = description,
        priority = Priority.valueOf(priority),
        status = Status.valueOf(status),
        createdAt = createdAt,
        deadline = deadline,
        completedAt = completedAt
    )
