package com.example.cs492finalproject.data

import com.example.cs492finalproject.data.model.Recipe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CoroutineDispatcher
import okhttp3.Dispatcher

/**
 * A repository is used to act as an interface for the API
 * and perform our app's underlying CRUD data operations
 */

class RecipeRepository(
    private val service: TheMealDBService,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {



}
