package uk.gov.justice.digital.hmpps.changesomeonescellapi.config

import jakarta.validation.ValidationException
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatus.BAD_REQUEST
import org.springframework.http.HttpStatus.CONFLICT
import org.springframework.http.HttpStatus.FORBIDDEN
import org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR
import org.springframework.http.HttpStatus.LOCKED
import org.springframework.http.HttpStatus.NOT_FOUND
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.security.access.AccessDeniedException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.HandlerMethodValidationException
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import org.springframework.web.servlet.resource.NoResourceFoundException
import uk.gov.justice.hmpps.kotlin.common.ErrorResponse
import java.util.UUID

@RestControllerAdvice
class ChangeSomeonesCellApiExceptionHandler {
  @ExceptionHandler(ValidationException::class)
  fun handleValidationException(e: ValidationException): ResponseEntity<ErrorResponse> = ResponseEntity
    .status(BAD_REQUEST)
    .body(
      ErrorResponse(
        status = BAD_REQUEST,
        userMessage = "Validation failure: ${e.message}",
        developerMessage = e.message,
      ),
    ).also { log.info("Validation exception: {}", e.message) }

  @ExceptionHandler(HttpMessageNotReadableException::class)
  fun handleHttpMessageNotReadableException(e: HttpMessageNotReadableException): ResponseEntity<ErrorResponse> = ResponseEntity
    .status(BAD_REQUEST)
    .body(
      ErrorResponse(
        status = BAD_REQUEST,
        userMessage = "Validation failure: Couldn't read request body",
        developerMessage = e.message,
      ),
    ).also { log.info("Could not read request body: {}", e.message) }

  @ExceptionHandler(MethodArgumentNotValidException::class)
  fun handleMethodArgumentNotValidException(e: MethodArgumentNotValidException): ResponseEntity<ErrorResponse> = ResponseEntity
    .status(BAD_REQUEST)
    .body(
      ErrorResponse(
        status = BAD_REQUEST,
        userMessage = "Validation failure: ${e.message}",
        developerMessage = e.message,
      ),
    ).also { log.info("Method argument not valid exception: {}", e.message) }

  @ExceptionHandler(MissingServletRequestParameterException::class)
  fun handleMissingServletRequestParameterException(e: MissingServletRequestParameterException): ResponseEntity<ErrorResponse> = ResponseEntity
    .status(BAD_REQUEST)
    .body(
      ErrorResponse(
        status = BAD_REQUEST,
        userMessage = "Validation failure: ${e.message}",
        developerMessage = e.message,
      ),
    ).also { log.info("Missing request parameter: {}", e.message) }

  @ExceptionHandler(MethodArgumentTypeMismatchException::class)
  fun handleMethodArgumentTypeMismatchException(e: MethodArgumentTypeMismatchException): ResponseEntity<ErrorResponse> = ResponseEntity
    .status(BAD_REQUEST)
    .body(
      ErrorResponse(
        status = BAD_REQUEST,
        userMessage = "Validation failure: ${e.name} is not valid",
        developerMessage = e.message,
      ),
    ).also { log.info("Request parameter of the wrong type: {}", e.message) }

  @ExceptionHandler(HandlerMethodValidationException::class)
  fun handleHandlerMethodValidationException(e: HandlerMethodValidationException): ResponseEntity<ErrorResponse> = ResponseEntity
    .status(BAD_REQUEST)
    .body(
      ErrorResponse(
        status = BAD_REQUEST,
        userMessage = "Validation failure: ${e.allErrors.joinToString { it.defaultMessage ?: "invalid" }}",
        developerMessage = e.message,
      ),
    ).also { log.info("Request parameter not valid: {}", e.message) }

  @ExceptionHandler(PrisonerNotFoundException::class)
  fun handlePrisonerNotFoundException(e: PrisonerNotFoundException): ResponseEntity<ErrorResponse> = ResponseEntity
    .status(NOT_FOUND)
    .body(
      ErrorResponse(
        status = NOT_FOUND,
        errorCode = ErrorCode.PrisonerNotFound.name,
        userMessage = "Not found: ${e.message}",
        developerMessage = e.message,
      ),
    ).also { log.info("Prisoner not found: {}", e.message) }

  @ExceptionHandler(BedAssignmentNotFoundException::class)
  fun handleBedAssignmentNotFoundException(e: BedAssignmentNotFoundException): ResponseEntity<ErrorResponse> = ResponseEntity
    .status(NOT_FOUND)
    .body(
      ErrorResponse(
        status = NOT_FOUND,
        errorCode = ErrorCode.BedAssignmentNotFound.name,
        userMessage = "Not found: ${e.message}",
        developerMessage = e.message,
      ),
    ).also { log.info("Not found: {}", e.message) }

  @ExceptionHandler(PrisonerNotInPrisonException::class)
  fun handlePrisonerNotInPrisonException(e: PrisonerNotInPrisonException): ResponseEntity<ErrorResponse> = ResponseEntity
    .status(NOT_FOUND)
    .body(
      ErrorResponse(
        status = NOT_FOUND,
        errorCode = ErrorCode.PrisonerNotInPrison.name,
        userMessage = "Not found: ${e.message}",
        developerMessage = e.message,
      ),
    ).also { log.info("Prisoner not in prison: {}", e.message) }

  @ExceptionHandler(CellMovementReasonNotFoundException::class)
  fun handleCellMovementReasonNotFoundException(e: CellMovementReasonNotFoundException): ResponseEntity<ErrorResponse> = ResponseEntity
    .status(NOT_FOUND)
    .body(
      ErrorResponse(
        status = NOT_FOUND,
        errorCode = ErrorCode.CellMovementReasonNotFound.name,
        userMessage = "Not found: ${e.message}",
        developerMessage = e.message,
      ),
    ).also { log.debug("Cell movement reason not found: {}", e.message) }

  @ExceptionHandler(DuplicateCellMovementException::class)
  fun handleDuplicateCellMovementException(e: DuplicateCellMovementException): ResponseEntity<ErrorResponse> = ResponseEntity
    .status(CONFLICT)
    .body(
      ErrorResponse(
        status = CONFLICT,
        errorCode = ErrorCode.DuplicateCellMovement.name,
        userMessage = "Conflict: ${e.message}",
        developerMessage = e.message,
      ),
    ).also { log.info("Duplicate cell movement: {}", e.message) }

  @ExceptionHandler(DuplicateBedAssignmentException::class)
  fun handleDuplicateBedAssignmentException(e: DuplicateBedAssignmentException): ResponseEntity<DuplicateBedAssignmentErrorResponse> = ResponseEntity
    .status(CONFLICT)
    .body(
      DuplicateBedAssignmentErrorResponse(
        status = CONFLICT,
        errorCode = ErrorCode.DuplicateBedAssignment.name,
        userMessage = "Conflict: ${e.message}",
        developerMessage = e.message,
        moreInfo = mapOf(
          "prisonerNumber" to e.prisonerNumber,
          "bookingId" to e.bookingId.toString(),
          "sequence" to e.sequence.toString(),
          "existingId" to e.existingId.toString(),
        ),
      ),
    ).also { log.info("Duplicate bed assignment: {}", e.message) }

  // The two that whereabouts-api threw away by mapping every prison-api error to a 500. The UI's
  // cell-not-available page and its "open in P-NOMIS" message both depend on getting these back.
  @ExceptionHandler(CellNotAvailableException::class)
  fun handleCellNotAvailableException(e: CellNotAvailableException): ResponseEntity<ErrorResponse> = ResponseEntity
    .status(BAD_REQUEST)
    .body(
      ErrorResponse(
        status = BAD_REQUEST,
        errorCode = ErrorCode.CellNotAvailable.name,
        userMessage = "Validation failure: ${e.message}",
        developerMessage = e.message,
      ),
    ).also { log.info("Cell not available: {}", e.message) }

  @ExceptionHandler(CellSwapUnavailableException::class)
  fun handleCellSwapUnavailableException(e: CellSwapUnavailableException): ResponseEntity<ErrorResponse> = ResponseEntity
    .status(BAD_REQUEST)
    .body(
      ErrorResponse(
        status = BAD_REQUEST,
        errorCode = ErrorCode.CellSwapUnavailable.name,
        userMessage = "Validation failure: ${e.message}",
        developerMessage = e.message,
      ),
    ).also { log.error("Cell swap unavailable - check the prison's CSWAP location: {}", e.message) }

  @ExceptionHandler(PrisonerRecordLockedException::class)
  fun handlePrisonerRecordLockedException(e: PrisonerRecordLockedException): ResponseEntity<ErrorResponse> = ResponseEntity
    .status(LOCKED)
    .body(
      ErrorResponse(
        status = LOCKED,
        errorCode = ErrorCode.PrisonerRecordLocked.name,
        userMessage = "Locked: ${e.message}",
        developerMessage = e.message,
      ),
    ).also { log.info("Prisoner record locked: {}", e.message) }

  @ExceptionHandler(NoResourceFoundException::class)
  fun handleNoResourceFoundException(e: NoResourceFoundException): ResponseEntity<ErrorResponse> = ResponseEntity
    .status(NOT_FOUND)
    .body(
      ErrorResponse(
        status = NOT_FOUND,
        userMessage = "No resource found failure: ${e.message}",
        developerMessage = e.message,
      ),
    ).also { log.info("No resource found exception: {}", e.message) }

  @ExceptionHandler(AccessDeniedException::class)
  fun handleAccessDeniedException(e: AccessDeniedException): ResponseEntity<ErrorResponse> = ResponseEntity
    .status(FORBIDDEN)
    .body(
      ErrorResponse(
        status = FORBIDDEN,
        userMessage = "Forbidden: ${e.message}",
        developerMessage = e.message,
      ),
    ).also { log.debug("Forbidden (403) returned: {}", e.message) }

  @ExceptionHandler(Exception::class)
  fun handleException(e: Exception): ResponseEntity<ErrorResponse> = ResponseEntity
    .status(INTERNAL_SERVER_ERROR)
    .body(
      ErrorResponse(
        status = INTERNAL_SERVER_ERROR,
        userMessage = "Unexpected error: ${e.message}",
        developerMessage = e.message,
      ),
    ).also { log.error("Unexpected exception", e) }

  private companion object {
    private val log = LoggerFactory.getLogger(this::class.java)
  }
}

class PrisonerNotFoundException(prisonerNumber: String) : Exception("No prisoner found for prisoner number $prisonerNumber")

class BedAssignmentNotFoundException(
  prisonerNumber: String,
  bookingId: Long,
  sequence: Int,
) : Exception("No bed assignment found for prisoner $prisonerNumber with booking id $bookingId and sequence $sequence")

class PrisonerNotInPrisonException(prisonerNumber: String) : Exception("Prisoner $prisonerNumber is not currently in a prison and cannot be moved")

class DuplicateCellMovementException(prisonerNumber: String, locationKey: String) : Exception("Prisoner $prisonerNumber was already moved to $locationKey moments ago")

class DuplicateBedAssignmentException(
  val prisonerNumber: String,
  val bookingId: Long,
  val sequence: Int,
  val existingId: UUID? = null,
) : Exception("Prisoner $prisonerNumber already has a bed assignment for Nomis id $bookingId-$sequence with existing id $existingId")

/**
 * No cell movement is recorded against this bed assignment, in either our own records or the ones
 * migrated from whereabouts.
 *
 * Routine rather than exceptional: most bed assignments in NOMIS were never made through DPS at
 * all, so a caller walking a prisoner's location history should expect this for most rows. Logged
 * at debug for that reason, and it is the behaviour whereabouts already had.
 */
class CellMovementReasonNotFoundException(bookingId: Long, bedAssignmentSequence: Int) : Exception("No cell movement recorded for booking $bookingId bed assignment $bedAssignmentSequence")

/**
 * prison-api rejected the move: the cell is full, not a cell or reception, inactive, in a
 * different prison, or the reason code is unknown. It returns all of these as a 400 with one
 * combined message, so we pass its message through rather than guessing which it was.
 */
class CellNotAvailableException(message: String?) : Exception(message ?: "The cell is not available")

/**
 * prison-api could not perform a cell swap: the prison has no CSWAP location configured, or more
 * than one. Deliberately not a [CellNotAvailableException] — there is no destination cell to
 * reject and no capacity involved, and telling the user to pick a different cell would be
 * nonsense. This is an estate configuration fault, so it is logged at error level.
 */
class CellSwapUnavailableException(message: String?) : Exception(message ?: "No cell swap location is available at this prison")

/** prison-api could not lock the booking row - someone has the prisoner open in P-NOMIS. */
class PrisonerRecordLockedException : Exception("Resource locked, possibly in use in P-Nomis.")

data class DuplicateBedAssignmentErrorResponse(
  val status: HttpStatus,
  val errorCode: String? = null,
  val userMessage: String? = null,
  val developerMessage: String? = null,
  val moreInfo: Map<String, Any>,
)
