package com.pos.ui.contextutils.printer

/**
 * Provides various font alignment functions for formatting strings, primarily for display purposes.
 * This class offers methods to align text to the center or right with different width constraints and spacing rules.
 * These functions often pad strings with spaces to achieve the desired alignment within a fixed-width space.
 */
object FontAlignment {
    /**
     * Aligns the given string to the center within a fixed width of 38 characters.
     *
     * @param data The string to be aligned.
     * @return The string padded with spaces on the left to achieve center alignment within a 38-character width.
     *         If the input string's length is greater than or equal to 38, the original string is returned without modification.
     */
    fun alignCenterSize1(data: String): String {
        val totalWidth = 38
        return data.padStart((totalWidth + data.length) / 2)
    }

    /**
     * Aligns the given string to the center within a fixed width of 28 characters.
     *
     * If the input string's length is less than 28, it pads the string with spaces
     * on the left to achieve center alignment.  If the string's length is 28 or
     * greater, it returns the original string unchanged.  Note that because the
     * total width (28) is an even number, the padding will result in a slightly
     * left-aligned string in the case of odd-length inputs.
     *
     * @param data The string to align.
     * @return The center-aligned string, or the original string if it's length is
     *         28 or more.
     */
    fun alignCenterSize2(data: String): String {
        val totalWidth = 28
        return if (data.length < totalWidth) {
            data.padStart((totalWidth + data.length) / 2)
        } else {
            data
        }
    }

    /**
     * Centers a string within a field of width 20 by padding it with spaces on the left.
     *
     * If the input string's length is less than 20, it pads the string on the left with spaces to center it within a 20-character wide field.
     * If the string is 20 characters or longer, it returns the original string without modification.
     *
     * @param data The string to be centered.
     * @return The centered string, padded with spaces on the left if its length is less than 20, or the original string otherwise.
     *
     * Example:
     * ```
     * alignCenterSize3("Hello")  // returns "       Hello"
     * alignCenterSize3("This is a long string") // returns "This is a long string"
     * ```
     */
    fun alignCenterSize3(data: String): String {
        val totalWidth = 20
        return if (data.length < totalWidth) {
            data.padStart((totalWidth + data.length) / 2)
        } else {
            data
        }
    }

    /**
     * Aligns a string to the right within a fixed width of 19 characters.
     *
     * If the input string's length is less than 19, it pads the string with leading spaces
     * to achieve a total width of 19. If the input string's length is already 19 or greater,
     * it returns the original string without modification.
     *
     * @param data The string to be aligned.
     * @return The right-aligned string, padded with spaces if necessary.
     */
    fun alignRightSize2T(data: String): String {
        val totalWidth = 19 // 1 (data) + 18 (spaces) in the original max case
        return if (data.length < totalWidth) {
            data.padStart(totalWidth)
        } else {
            data
        }
    }


    /**
     * Aligns a string to the right within a field of 19 characters.
     *
     * If the input string `data` has a length less than 19, it is padded with spaces on the left
     * to reach a total width of 19 characters.  If the input string has a length greater than or equal to 19,
     * it's prepended with 6 spaces.  This likely mimics behavior observed in the original code this function replaces,
     * where a specific fallback padding was used when the data was too long.
     *
     * @param data The string to be right-aligned.
     * @return The right-aligned string, either padded to a width of 19 or prepended with 6 spaces.
     */
    fun alignRightSize2(data: String): String {
        val totalWidth = 19 // Max length: 1 (char) + 18 (spaces)
        return if (data.length < totalWidth) {
            data.padStart(totalWidth)
        } else {
            "      $data" // fallback padding like in the original else case
        }
    }


    /**
     * Right-aligns a string within a field of width 19 characters.
     *
     * If the input string `data` has a length less than or equal to 12, it's padded with spaces on the left
     * to achieve a total width of 19 characters.
     * If the length of `data` exceeds 12, a fallback alignment with 5 leading spaces is applied.  This fallback
     * prevents the string from being truncated and ensures some visual alignment, even though it no longer
     * conforms to the 19-character width constraint.
     *
     * @param data The string to be right-aligned.
     * @return The right-aligned string.
     *
     * Examples:
     * alignRightSize222("short")  -> "             short" (length 19)
     * alignRightSize222("aVeryLongString") -> "     aVeryLongString" (length 20, due to fallback)
     * alignRightSize222("123456789012") -> "123456789012"
     * alignRightSize222("1234567890123") -> "     1234567890123"
     */
    fun alignRightSize222(data: String): String {
        val totalWidth = 19 // 1 character + 18 spaces
        return if (data.length <= 12) {
            data.padStart(totalWidth)
        } else {
            "     $data" // fallback for length > 12 (5 spaces)
        }
    }


    /**
     * Aligns a string to the right within a field of varying width.
     *
     * This function is designed to format strings for display in a column.  It pads strings
     * shorter than or equal to 12 characters with spaces on the left to achieve a total width of 19.
     * For strings longer than 12 characters, it adds a fixed 6-space padding on the left.  This results in a visual alignment
     * where shorter strings are right-aligned within a wider field, while longer strings "overflow" slightly to the left,
     * but maintain a consistent alignment relative to other long strings.
     *
     * @param data The string to align.
     * @return The right-aligned string with padding.
     *
     * Examples:
     *  - alignRightSize22("short")  returns "             short" (14 spaces + "short" = 19 characters)
     *  - alignRightSize22("This is a longer string") returns "      This is a longer string" (6 spaces + string)
     */
    fun alignRightSize22(data: String): String {
        val totalWidth = 19 // Max padding used for 1-character strings
        return if (data.length <= 12) {
            data.padStart(totalWidth)
        } else {
            "      $data" // 6 spaces for strings longer than 12
        }
    }

    /**
     * Aligns a string to the right within a fixed width of 18 characters, prioritizing readability for shorter strings.
     *
     * This function aims to provide a consistent visual alignment for EMI (Equated Monthly Installment) amounts or similar data,
     * making it easier to compare values at a glance.  For strings 12 characters or less, it uses padding with spaces on the left
     * to achieve right alignment. Strings longer than 12 characters are prepended with 3 spaces as a fallback, sacrificing
     * strict alignment for the sake of preventing truncation or distortion of the data.  The choice of 3 spaces for the fallback
     * provides a subtle visual cue that the string is likely exceeding the typical length expectation.
     *
     * @param data The string to align.  Expected to represent numerical values or short descriptive text.
     * @return The right-aligned string, padded or adjusted as described above.
     *
     * Examples:
     * alignRightSizeEmi("123.45")  returns "            123.45" (18 characters total)
     * alignRightSizeEmi("123456789012") returns "   123456789012" (15 characters total)
     * alignRightSizeEmi("A very long string") returns "   A very long string" (20 characters total)
     */
    fun alignRightSizeEmi(data: String): String {
        val totalWidth = 18 // Max alignment for 1-character string + 17 spaces
        return if (data.length <= 12) {
            data.padStart(totalWidth)
        } else {
            "   $data" // Fallback: 3 spaces for longer strings
        }
    }


    /**
     * Aligns a string to the right within a fixed width of 18 characters, primarily intended for displaying "Sizedge Reward" data.
     *
     * The alignment logic differs based on the input string's length:
     * - If the input string's length is less than or equal to 12 characters, it will be padded with spaces on the left to ensure right alignment within the 18-character width.  The padding calculation is `totalWidth - (12 - data.length)`, effectively right-aligning shorter strings relative to an assumed maximum reward string length of 12.
     * - If the input string's length exceeds 12 characters, a single space is prepended to the string. This handles cases where the reward description is longer than expected and prevents it from overflowing the intended display area.
     *
     * @param data The string representing the "Sizedge Reward" data to be aligned.
     * @return The aligned string, either padded on the left or prepended with a space, ready for display.
     */
    fun alignRightSizedgeReward(data: String): String {
        val totalWidth = 18 // Max width for alignment
        return if (data.length <= 12) {
            data.padStart(totalWidth - (12 - data.length))
        } else {
            " $data" // For length > 12
        }
    }



    /**
     * Aligns two strings, `leftValue` and `rightValue`, within a fixed width of 37 characters.
     *
     * This function aims to create a formatted string where `leftValue` is left-aligned and
     * `rightValue` is right-aligned within the 37-character width. The spacing between
     * the two strings is adjusted to achieve this alignment.
     *
     * **Behavior:**
     *
     * - **Valid `leftValue` Length (4-20 characters):** If the length of `leftValue` falls
     *   between 4 and 20 characters (inclusive), the function calculates the required
     *   number of spaces to fill the remaining width after accounting for both strings.
     *   - If sufficient space is available (spacesNeeded >= 0), it inserts the calculated
     *     number of spaces between the strings.
     *   - If `leftValue` is too long and overflows the available width (spacesNeeded < 0),
     *     it uses a default spacing of 5 spaces between the strings to avoid excessive
     *     truncation.
     *
     * - **Invalid `leftValue` Length (less than 4 or greater than 20 characters):**
     *   If the length of `leftValue` is outside the 4-20 character range, the function
     *   falls back to a default formatting, placing 5 spaces between `leftValue` and
     *   `rightValue`.  This handles cases where the input might not conform to the
     *   expected length constraints.
     *
     * **Assumptions:**
     *
     * - The function assumes a maximum total width of 37 characters.  This value is
     *   hardcoded and implicitly determines the maximum combined length of `leftValue`
     *   and `rightValue` that can be accommodated with proper alignment.  Strings that
     *   result in a formatted string longer than 37 characters, even after applying
     *   spacing, will not be truncated by this function.
     *
     * **Return Value:**
     *
     * - A string representing the aligned `leftValue` and `rightValue`, with spacing
     *   adjusted to fit within the 37-character width (where possible, given length
     *   constraints).
     *
     * **Example:**
     *
     * ```kotlin
     */
    fun leftRightAlignment(leftValue: String, rightValue: String): String {
        val leftLength = leftValue.length
        val rightLength = rightValue.length
        val totalWidth = 37 // Maximum width based on the longest case (leftLength=4, rightLength=1)

        return when (leftLength) {
            in 4..20 -> {
                val spacesNeeded = totalWidth - leftLength - rightLength
                if (spacesNeeded >= 0) {
                    leftValue + " ".repeat(spacesNeeded) + rightValue
                } else {
                    leftValue + " ".repeat(5) + rightValue // Default spacing for overflow
                }
            }

            else -> "$leftValue     $rightValue" // Default case
        }
    }


    /**
     * Aligns the given string to the right within a field of size 18 characters.
     *
     * If the input string's length is less than or equal to 12, it pads the string with spaces on the left
     * to achieve a total length of 18. If the string's length exceeds 12, it returns the original string without modification.
     *
     * @param data The string to align.
     * @return The right-aligned string, padded with spaces if necessary, or the original string if its length is greater than 12.
     */
    fun alignRightSize6(data: String): String {
        val dataLength = data.length

        return when (dataLength) {
            1 -> "            $data"  // 13 spaces
            2 -> "           $data"  // 12 spaces
            3 -> "          $data"  // 11 spaces
            4 -> "         $data"  // 10 spaces
            5 -> "        $data"  // 9 spaces
            6 -> "       $data"  // 8 spaces
            7 -> "      $data"  // 7 spaces
            8 -> "     $data"  // 6 spaces
            9 -> "    $data"  // 5 spaces
            10 -> "   $data" // 4 spaces
            11 -> "  $data" // 3 spaces
            12 -> " $data" // 2 spaces
            else -> data
        }
    }

    /**
     * Aligns the given string to the right within a field of size 12 characters.
     *
     * If the input string's length is less than or equal to 12, it pads the string with spaces on the left
     * to achieve a total length of 12. If the string's length exceeds 12, it returns the original string unchanged.
     *
     * @param data The string to be aligned.
     * @return The right-aligned string, padded with spaces if necessary, or the original string if its length is greater than 12.
     *
     * Examples:
     *   alignRightSize7("a") == "          a"
     *   alignRightSize7("ab") == "         ab"
     *   alignRightSize7("abc") == "        abc"
     *   alignRightSize7("abcd") == "       abcd"
     *   alignRightSize7("abcde") == "      abcde"
     *   alignRightSize7("abcdef") == "     abcdef"
     *   alignRightSize7("abcdefg") == "    abcdefg"
     *   alignRightSize7("abcdefgh") == "   abcdefgh"
     *   alignRightSize7("abcdefghi") == "  abcdefghi"
     *   alignRightSize7("abcdefghij") == " abcdefghij"
     *   alignRightSize7("abcdefghijk") == " abcdefghijk"
     *   alignRightSize7("abcdefghijkl") == " abcdefghijkl"
     *   alignRightSize7("abcdefghijklm") == "abcdefghijklm"
     */
    fun alignRightSize7(data: String): String {
        val dataLength = data.length

        return when (dataLength) {
            1 -> "          $data"  // 13 spaces
            2 -> "         $data"  // 12 spaces
            3 -> "        $data"  // 11 spaces
            4 -> "       $data"  // 10 spaces
            5 -> "      $data"  // 9 spaces
            6 -> "     $data"  // 8 spaces
            7 -> "    $data"  // 7 spaces
            8 -> "   $data"  // 6 spaces
            9 -> "  $data"  // 5 spaces
            10 -> " $data"  // 4 spaces
            11 -> " $data" // 3 spaces
            12 -> " $data"// 2 spaces
            else -> data
        }
    }


    /**
     * Aligns the input string `data` to the right within a field of size 14 characters.
     *
     * If the length of `data` is less than 14, it pads the string with spaces on the left
     * to achieve a total length of 14. If the length is greater than or equal to 14,
     * it returns a string with a single leading space followed by the original data,
     * effectively truncating the string to fit within the 14-character field.
     *
     * @param data The string to be aligned.
     * @return The right-aligned string with a total length of 14 characters.
     */
    fun alignRightSize5(data: String): String {
        val dataLength = data.length

        return when (dataLength) {
            1 -> "             $data"  // 13 spaces
            2 -> "            $data"  // 12 spaces
            3 -> "           $data"  // 11 spaces
            4 -> "          $data"  // 10 spaces
            5 -> "         $data"  // 9 spaces
            6 -> "        $data"   // 8 spaces
            7 -> "       $data"    // 7 spaces
            8 -> "      $data"     // 6 spaces
            9 -> "     $data"      // 5 spaces
            10 -> "    $data"      // 4 spaces
            11 -> "   $data"       // 3 spaces
            12 -> "  $data"        // 2 spaces
            else -> " $data"       // 1 space
        }
    }

    /**
     * Aligns two strings, `leftValue` and `rightValue`, to the left and right respectively within a fixed-width field.
     *
     * The function assumes the `leftValue` has a length of 10 characters.  It then adjusts the spacing between the two strings
     * to ensure the resulting string has a total length that decreases as the length of `rightValue` increases,  maintaining a consistent visual alignment.
     *
     * @param leftValue The string to be aligned to the left.  Must have a length of 10.
     * @param rightValue The string to be aligned to the right.
     * @return A string containing the aligned `leftValue` and `rightValue`, separated by spaces.  Returns an empty string if `leftValue`'s length is not 10.
     *
     * The total length of the returned string varies depending on the length of `rightValue` as follows:
     *  - `rightValue` length | Total string length
     *  - 1                 | 28
     *  - 2                 | 27
     *  - 3                 | 26
     *  - ...               | ...
     *  - 17                | 12
     *  - other             | 11 (including empty `rightValue`)
     */
    fun leftRightAlignmentSize2(leftValue: String, rightValue: String): String {
        var data: String? = null
        val leftLength = leftValue.length
        val rightLength = rightValue.length

        if (leftLength == 10) {
            when (rightLength) {
                1 -> data = "$leftValue                  $rightValue" // 28
                2 -> data = "$leftValue                 $rightValue" // 27
                3 -> data = "$leftValue                $rightValue" // 26
                4 -> data = "$leftValue               $rightValue" // 25
                5 -> data = "$leftValue              $rightValue" // 24
                6 -> data = "$leftValue             $rightValue" // 23
                7 -> data = "$leftValue            $rightValue" // 22
                8 -> data = "$leftValue           $rightValue" // 21
                9 -> data = "$leftValue          $rightValue" // 20
                10 -> data = "$leftValue         $rightValue" // 19
                11 -> data = "$leftValue        $rightValue" // 18
                12 -> data = "$leftValue       $rightValue" // 17
                13 -> data = "$leftValue      $rightValue" // 16
                14 -> data = "$leftValue     $rightValue" // 15
                15 -> data = "$leftValue    $rightValue" // 14
                16 -> data = "$leftValue   $rightValue" // 13
                17 -> data = "$leftValue  $rightValue" // 12
                else -> data = "$leftValue $rightValue" // 11
            }
        }

        return data ?: ""
    }


}