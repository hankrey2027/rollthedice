package com.example.mydice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DiceRollerApp()
        }
    }
}

@Composable
fun DiceRollerApp() {
    var dieIndex1 by remember { mutableIntStateOf(0) }
    var dieIndex2 by remember { mutableIntStateOf(0) }
    
    // Remaining value needed to "clear" the current roll
    var currentRollRemaining by remember { mutableIntStateOf(0) }

    // Controls whether the win trophy popup is visible
    var showTrophyDialog by remember { mutableStateOf(false) }


    // Set of all tiles that have been shut
    val shutTiles = remember { mutableStateListOf<Int>() }

    //AI helped consolidate the dice pictures and made it easier to use
    // Array containing the drawable resources for the dice faces
    val dieArray = intArrayOf(
        R.drawable.dice1, R.drawable.dice2, R.drawable.dice3,
        R.drawable.dice4, R.drawable.dice5, R.drawable.dice6
    )


    val isGameOver = currentRollRemaining > 0 && (1..9).none { it !in shutTiles && it <= currentRollRemaining }
    val isGameWon = shutTiles.size == 9


    // Show the trophy dialog as soon as the player wins
    LaunchedEffect(isGameWon) {
        if (isGameWon) showTrophyDialog = true
    }

    // Win Trophy Popup
    if (showTrophyDialog) {
        Dialog(onDismissRequest = { showTrophyDialog = false }) {
            Column(
                modifier = Modifier
                    .background(Color.White, shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = " 🎉 CONGRATS 🎉 ",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4CAF50)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Image(
                    painter = painterResource(id = R.drawable.wintrophy),
                    contentDescription = "Win Trophy",
                    modifier = Modifier.size(200.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { showTrophyDialog = false }) {
                    Text("Close")
                }
            }
        }
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Shut the Box",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Dice Display
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = dieArray[dieIndex1]),
                contentDescription = "Die 1",
                modifier = Modifier.size(100.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Image(
                painter = painterResource(id = dieArray[dieIndex2]),
                contentDescription = "Die 2",
                modifier = Modifier.size(100.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Status Text
        if (isGameWon) {
            Text("YOU SHUT THE BOX!", fontSize = 24.sp, color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold)
        } else if (isGameOver) {
            Text("No moves left, Game Over.", fontSize = 22.sp, color = MaterialTheme.colorScheme.error)
        } else if (currentRollRemaining > 0) {
            Text("Remaining to shut: $currentRollRemaining", fontSize = 22.sp)
        } else if ( shutTiles.isNotEmpty()) {
            Text("Roll Again", fontSize = 22.sp)
        } else {
            Text("Roll the dice to start!", fontSize = 22.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Action Buttons
        Row {
            Button(
                onClick = {
                    dieIndex1 = rollDie()
                    dieIndex2 = rollDie()
                    currentRollRemaining = (dieIndex1 + 1) + (dieIndex2 + 1)
                },
                // Only allow rolling if the previous roll is fully spent
                enabled = currentRollRemaining == 0 && !isGameWon
            ) {
                Text("Roll Dice")
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Button(
                onClick = {
                    shutTiles.clear()
                    currentRollRemaining = 0
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text("Reset Game")
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // 3x3 Grid of Tiles
        ClickableGrid(
            shutTiles = shutTiles,
            currentRollRemaining = currentRollRemaining,
            onTileClick = { tileValue ->
                shutTiles.add(tileValue)
                currentRollRemaining -= tileValue
            }
        )
    }
}


//AI helped develop the clickable grid
//Helped with the clickable function, and how to create it all without needing many lines of code
@Composable
fun ClickableGrid(
    shutTiles: List<Int>,
    currentRollRemaining: Int,
    onTileClick: (Int) -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        repeat(3) { rowIndex ->
            Row {
                repeat(3) { colIndex ->
                    val tileValue = rowIndex * 3 + colIndex + 1
                    val isAlreadyShut = tileValue in shutTiles

                    // I asked AI to outline the game rules:
                    // Button is enabled only if:
                    // 1. It hasn't been shut yet
                    // 2. Its value is less than or equal to what's left of the current roll
                    // 3. There is actually an active roll (remaining > 0)
                    val canBeShut = !isAlreadyShut && tileValue <= currentRollRemaining

                    Button(
                        onClick = { onTileClick(tileValue) },
                        enabled = canBeShut,
                        modifier = Modifier
                            .padding(6.dp)
                            .size(70.dp),
                        colors = if (isAlreadyShut) {
                            ButtonDefaults.buttonColors(containerColor = Color.LightGray)
                        } else {
                            ButtonDefaults.buttonColors()
                        }
                    ) {
                        Text(
                            text = "$tileValue",
                            fontSize = 20.sp,
                            color = if (isAlreadyShut) Color.Gray else Color.White
                        )
                    }
                }
            }
        }
    }
}

fun rollDie(): Int {
    return (0..5).random()
}

@Preview(showBackground = true)
@Composable
fun DicePreview() {
    DiceRollerApp()
}
