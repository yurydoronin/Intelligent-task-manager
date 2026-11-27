package task.manager.input.adapters.http

import arrow.core.Either
import java.time.Instant
import java.util.UUID
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import task.manager.application.ports.input.queries.GetActiveTaskResult
import task.manager.application.ports.input.queries.GetTaskUseCase
import task.manager.types.error.BusinessError

@RestController
@RequestMapping("/api/v1/task/active")
class GetActiveTaskController(
    private val useCase: GetTaskUseCase
) {
    @GetMapping
    fun get(): ResponseEntity<List<ActiveTaskResponse>> =
        useCase.execute()
            .fold(
                ifLeft = { ResponseEntity.status(HttpStatus.NOT_FOUND).build() },
                ifRight = { ResponseEntity.ok(it.toResponse()) }
            )
}

/**
 * (DTO) HTTP-Response containing the list with active tasks
 */
data class ActiveTaskResponse(
    private val id: UUID,
    private val name: String,
    private val description: String?,
    private val priority: String,
    private val status: String,
    private val createdAt: Instant,
    private val deadline: Instant?,
    private val completedAt: Instant?
)

private fun List<GetActiveTaskResult>.toResponse(): List<ActiveTaskResponse> =
    map { it.toResponse() }

private fun GetActiveTaskResult.toResponse(): ActiveTaskResponse =
    ActiveTaskResponse(
        id = taskId.id,
        name = name.value,
        description = description,
        priority = priority.name,
        status = status.name,
        createdAt = createdAt,
        deadline = deadline,
        completedAt = completedAt,
    )
