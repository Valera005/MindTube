package com.example.mindtube.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.mindtube.R

@Composable
fun SearchBar(
    initialValue: String = "",
    onSearchAction: (String) -> Unit
) {

    var searchPrompt by remember(initialValue) { mutableStateOf(initialValue) };

    OutlinedTextField(
        value = searchPrompt,
        modifier = Modifier.width(300.dp),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = MaterialTheme.colorScheme.onBackground,
            focusedBorderColor = MaterialTheme.colorScheme.secondary,
        ),
        placeholder = {
            androidx.compose.material3.Text(
                text = stringResource(R.string.enter_search_query),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        },
        trailingIcon = {
            Icon(Icons.Default.Search, contentDescription = stringResource(R.string.search))
        },
        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(
            onDone = {
                if (searchPrompt.isNotBlank()) {
                    onSearchAction(searchPrompt)
                }
            }),
        onValueChange = {
            searchPrompt = it;
        },
        singleLine = true)
}

@Composable
fun CompactSearchBar(
    initialValue: String = "",
    onSearchAction: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchPrompt by remember(initialValue) { mutableStateOf(initialValue) };

    TextField(
        value = searchPrompt,
        onValueChange = { searchPrompt = it },
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = TextFieldDefaults.colors(
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
            focusedIndicatorColor = MaterialTheme.colorScheme.secondary,
        ),
        leadingIcon = {
            Icon(Icons.Default.Search, contentDescription = stringResource(R.string.search))
        },
        placeholder = {
            androidx.compose.material3.Text(
                text = stringResource(R.string.search_placeholder),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        },
        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(
            onSearch = {
                if (searchPrompt.isNotBlank()) {
                    onSearchAction(searchPrompt)
                }
            }
        ),
        singleLine = true
    )
}