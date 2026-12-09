package dev.alvr.katana.features.lists.data.mappers.responses

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.equals.shouldBeEqual
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import kotlinx.datetime.LocalDate

internal class DateMapperTest :
    FreeSpec(
        {
            "valid date should be mapped to date" {
                dateMapper(day = 13, month = 4, year = 2022).shouldNotBeNull() shouldBeEqual
                    LocalDate(year = 2022, month = 4, day = 13)
            }

            listOf(
                    Triple(null, null, null),
                    Triple(13, null, null),
                    Triple(null, 4, null),
                    Triple(null, null, 2022),
                    Triple(first = 13, second = 4, third = null),
                    Triple(13, null, 2022),
                    Triple(first = null, second = 4, third = 2022),
                )
                .forEach { (day, month, year) ->
                    "invalid date ${day ?: "null"}/${month ?: "null"}/${year ?: "null"} should be mapped to null" {
                        dateMapper(day, month, year).shouldBeNull()
                    }
                }
        },
    )
