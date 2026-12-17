package com.sergeyholopov.bugborder

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class BugborderApplication

fun main(args: Array<String>) {
	runApplication<BugborderApplication>(*args)
}
