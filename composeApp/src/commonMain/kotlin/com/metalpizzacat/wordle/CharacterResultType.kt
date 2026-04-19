package com.metalpizzacat.wordle

enum class CharacterResultType(val color: Long, val textColor: Long) {
    UNKNOWN(0xffFEFEFE, 0xff111111),
    INCORRECT(0xff505050, 0xffffffff),
    WRONG_POSITION(0xffffCE1B, 0xffffffff),
    CORRECT(0xff0067f4, 0xffffffff)
}