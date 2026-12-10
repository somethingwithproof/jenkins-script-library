// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

/*
 * MIT License
 *
 * Copyright (c) 2023-2025 Thomas Vincent
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.github.thomasvincent.jenkinsscripts.util

import com.cloudbees.groovy.cps.NonCPS
import java.util.logging.Level
import java.util.logging.Logger

/**
 * Provides standardized error handling for Jenkins scripts.
 *
 * This utility centralizes error handling logic to ensure:
 * - Consistent error reporting
 * - Proper logging with appropriate log levels
 * - Helpful user-facing error messages
 *
 * @author Thomas Vincent
 * @since 1.1.0
 */
class ErrorHandler {

    /**
     * Handles an exception consistently, logging it with the appropriate level.
     *
     * @param operation Description of the operation that failed
     * @param e The exception to handle
     * @param logger The logger to use
     * @param level Optional log level (defaults to SEVERE)
     */
    @NonCPS
    static void handleError(String operation, Exception e, Logger logger, Level level = Level.SEVERE) {
        String errorMessage = formatErrorMessage(operation, e)
        logger.log(level, errorMessage, e)
    }

    /**
     * Handles an exception and returns a default value.
     *
     * Use this method in cases where the operation should continue despite the error,
     * but with a fallback value.
     *
     * @param operation Description of the operation that failed
     * @param e The exception to handle
     * @param logger The logger to use
     * @param defaultValue The default value to return
     * @param level Optional log level (defaults to WARNING)
     * @return The default value
     */
    @NonCPS
    static <T> T handleErrorWithDefault(
            String operation, Exception e, Logger logger, T defaultValue, Level level = Level.WARNING) {
        String errorMessage = formatErrorMessage(operation, e)
        logger.log(level, errorMessage, e)
        return defaultValue
    }

    /**
     * Wraps an operation with standard error handling, logging and rethrowing any exception.
     *
     * @param operation Description of the operation
     * @param action The closure to execute
     * @param logger The logger to use
     * @return The result of the action
     */
    @NonCPS
    @SuppressWarnings('CatchException')
    static <T> T withErrorHandling(String operation, Closure<T> action, Logger logger) {
        try {
            return action()
        } catch (InterruptedException e) {
            // Includes FlowInterruptedException (build abort): never log it as a failure.
            Thread.currentThread().interrupt()
            throw e
        } catch (Exception e) { // NOSONAR - Generic error handler needs to catch all exceptions
            handleError(operation, e, logger)
            throw e
        }
    }

    /**
     * Wraps an operation with standard error handling, returning defaultValue on error (including null).
     *
     * @param operation Description of the operation
     * @param action The closure to execute
     * @param logger The logger to use
     * @param defaultValue The default value to return on error (may be null)
     * @return The result of the action or defaultValue on error
     */
    @NonCPS
    @SuppressWarnings('CatchException')
    static <T> T withErrorHandling(String operation, Closure<T> action, Logger logger, T defaultValue) {
        try {
            return action()
        } catch (InterruptedException e) {
            // An interrupt (or build abort) must not be turned into the default value.
            Thread.currentThread().interrupt()
            throw e
        } catch (Exception e) { // NOSONAR - Generic error handler needs to catch all exceptions
            return handleErrorWithDefault(operation, e, logger, defaultValue)
        }
    }

    /**
     * Formats an error message for consistent presentation.
     *
     * @param operation Description of the operation that failed
     * @param e The exception that occurred
     * @return Formatted error message
     */
    // Made public to allow reuse and testing from external classes
    @NonCPS
    static String formatErrorMessage(String operation, Exception e) {
        StringBuilder errorMessage = new StringBuilder()
        if (operation) {
            errorMessage.append("Error during ${operation}")
        } else {
            errorMessage.append("Error")
        }
        if (e?.message) {
            errorMessage.append(": ${e.message}")
        }

        // Add root cause if available
        Throwable cause = e?.cause
        if (cause && cause != e) {
            errorMessage.append(" (Caused by: ${cause.class.simpleName}: ${cause.message ?: 'No message'})")
        }

        return errorMessage.toString()
    }
}
