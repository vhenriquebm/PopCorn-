package com.example.popcorn

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.popcorn.ui.PopCornNavHost
import com.example.popcorn.ui.PopCornTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val container = (application as PopCornApp).container

        setContent {
            PopCornTheme {
                PopCornNavHost(container = container)
            }
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    PopCornTheme { }
}
