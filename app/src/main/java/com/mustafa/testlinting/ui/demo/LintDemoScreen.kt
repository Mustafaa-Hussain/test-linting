package com.mustafa.testlinting.ui.demo

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun LintDemoScreen(modifier: Modifier = Modifier) {
    var counter = 0

    val value = remember {
        mutableStateOf(0)
    }

    Button(
        onClick = { counter = counter + 1 },
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .size(100.dp)
    ) {
        val message = "Click me"
        Text(text = message)
    }
}

@Composable
fun lowercaseComposable() {
    Text("This should start with uppercase")
}

@Composable
fun ModifierOrderDemo() {
    Button(
        onClick = { },
        modifier = Modifier
            .size(100.dp)
            .padding(16.dp)
            .fillMaxSize()
    ) {
        Text("Button")
    }
}

@Composable
fun StringTemplateDemo() {
    val name = "John"
    val greeting = "Welcome, " + name
    Text(text = greeting)
}

@Composable
fun MagicNumberDemo() {
    val price = 100.0
    val total = price * 1.05 + 2.50
    Text("Total: $total")
}

@Composable
fun UnusedParameterDemo(name: String) {
    Text("Hello World")
}
