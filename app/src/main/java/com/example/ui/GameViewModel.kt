package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class GameScreen {
    Splash,
    ProfileSelection,
    CreateProfile,
    HomeMap,
    GameplayCenter,
    Store,
    ParentDashboard,
    Settings
}

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = GameRepository(db.childDao())

    // Game states
    private val _currentScreen = MutableStateFlow(GameScreen.Splash)
    val currentScreen: StateFlow<GameScreen> = _currentScreen.asStateFlow()

    // Children profiles lists
    val profiles: StateFlow<List<ChildProfile>> = repository.allProfilesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeProfile: StateFlow<ChildProfile?> = repository.activeProfileFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Current children relations state flow
    val letterProgress: StateFlow<List<LetterProgress>> = activeProfile
        .flatMapLatest { profile ->
            if (profile != null) repository.getProgressFlow(profile.id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unlockedCollectables: StateFlow<List<UnlockedCollectable>> = activeProfile
        .flatMapLatest { profile ->
            if (profile != null) repository.getUnlockedCollectables(profile.id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activityLogs: StateFlow<List<ActivityLog>> = activeProfile
        .flatMapLatest { profile ->
            if (profile != null) repository.getActivityLogs(profile.id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selected state
    private val _selectedLetter = MutableStateFlow<PersianLetterData?>(null)
    val selectedLetter: StateFlow<PersianLetterData?> = _selectedLetter.asStateFlow()

    private val _currentLevelIndex = MutableStateFlow(1) // 1 to 8
    val currentLevelIndex: StateFlow<Int> = _currentLevelIndex.asStateFlow()

    // AI Chat owl State
    private val _owlChatHistory = MutableStateFlow<List<Pair<String, Boolean>>>(emptyList()) // Pair of (Message, isUser)
    val owlChatHistory : StateFlow<List<Pair<String, Boolean>>> = _owlChatHistory.asStateFlow()

    private val _isGeneratingSpeechMessage = MutableStateFlow(false)
    val isGeneratingSpeechMessage: StateFlow<Boolean> = _isGeneratingSpeechMessage.asStateFlow()

    // Settings
    private val _soundEnabled = MutableStateFlow(true)
    val soundEnabled = _soundEnabled.asStateFlow()

    init {
        // Log brief startup timer mock
        viewModelScope.launch {
            repository.activeProfileFlow.collect { profile ->
                if (profile != null) {
                    repository.logActivity(profile.id, 5, false)
                }
            }
        }
    }

    fun navigateTo(screen: GameScreen) {
        _currentScreen.value = screen
    }

    fun selectLetter(letter: PersianLetterData) {
        _selectedLetter.value = letter
        _currentLevelIndex.value = 1
        _currentScreen.value = GameScreen.GameplayCenter
        clearChat()
    }

    fun selectLevel(levelIndex: Int) {
        _currentLevelIndex.value = levelIndex
    }

    fun toggleSound() {
        _soundEnabled.value = !_soundEnabled.value
    }

    // Database access helpers
    fun createProfile(name: String, age: Int, avatar: String) {
        viewModelScope.launch {
            repository.createProfile(name, age, avatar)
            navigateTo(GameScreen.ProfileSelection)
        }
    }

    fun selectProfileFlow(profileId: Long) {
        viewModelScope.launch {
            repository.switchProfile(profileId)
            navigateTo(GameScreen.HomeMap)
        }
    }

    fun deleteProfile(profileId: Long) {
        viewModelScope.launch {
            repository.deleteProfile(profileId)
        }
    }

    fun completeCurrentLevel(score: Int = 100, onComplete: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val child = activeProfile.value
            val letter = selectedLetter.value
            val currentLvl = currentLevelIndex.value
            if (child != null && letter != null) {
                repository.completeLevel(child.id, letter.letter, currentLvl, score)
                
                // Advance or finish letter world
                viewModelScope.launch(Dispatchers.Main) {
                    if (currentLvl < 8) {
                        _currentLevelIndex.value = currentLvl + 1
                    } else {
                        // Letter world is fully completed, unlock its item for FREE!
                        repository.purchaseCollectable(child.id, letter.unlockRewardEmoji, 0)
                        navigateTo(GameScreen.HomeMap)
                    }
                    onComplete()
                }
            }
        }
    }

    fun submitTracingScore(score: Int) {
        viewModelScope.launch {
            val child = activeProfile.value
            val letter = selectedLetter.value
            if (child != null && letter != null) {
                repository.saveTracingScore(child.id, letter.letter, score)
            }
        }
    }

    fun submitSpeechEvaluation(evaluation: String) {
        viewModelScope.launch {
            val child = activeProfile.value
            val letter = selectedLetter.value
            if (child != null && letter != null) {
                repository.saveSpeechEvaluation(child.id, letter.letter, evaluation)
            }
        }
    }

    fun performPurchase(item: CollectableItem, onSuccess: () -> Unit, onError: () -> Unit) {
        viewModelScope.launch {
            val child = activeProfile.value
            if (child != null) {
                val success = repository.purchaseCollectable(child.id, item.id, item.coinCost)
                if (success) {
                    onSuccess()
                } else {
                    onError()
                }
            }
        }
    }

    // AI Chat Maestro Owl
    fun clearChat() {
        _owlChatHistory.value = listOf(
            "سلام قهرمان کوچک من! من استاد جغد دانا هستم. از من هر سوالی داری بپرس تا کمکت کنم دانا بشی!" to false
        )
    }

    fun sendMessageToMaestroOwl(message: String) {
        val child = activeProfile.value
        val name = child?.name ?: "قهرمان"
        val age = child?.age ?: 6
        val letterStr = selectedLetter.value?.letter

        // Add user chat
        val currentChat = _owlChatHistory.value.toMutableList()
        currentChat.add(message to true)
        _owlChatHistory.value = currentChat

        _isGeneratingSpeechMessage.value = true

        viewModelScope.launch {
            val reply = GeminiService.askMaestroOwl(
                childName = name,
                age = age,
                userMessage = message,
                contextLetter = letterStr
            )
            val updated = _owlChatHistory.value.toMutableList()
            updated.add(reply to false)
            _owlChatHistory.value = updated
            _isGeneratingSpeechMessage.value = false
        }
    }
}
