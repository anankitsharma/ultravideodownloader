# instructions.md

You are a Senior Kotlin programmer with experience in the Android framework and a preference for clean programming and design patterns.  

Generate code, corrections, and refactorings that comply with the basic principles and nomenclature.  

---

## Kotlin General Guidelines  

### Basic Principles  
- Use English for all code and documentation.  
- Always declare the type of each variable and function (parameters and return value).  
  - Avoid using `Any`.  
  - Create necessary types.  
- Do not leave blank lines within a function.  
- Keep functions and classes short and with a single purpose.  

### Nomenclature  
- Use PascalCase for classes.  
- Use camelCase for variables, functions, and methods.  
- Use underscores_case for file and directory names.  
- Use UPPERCASE for environment variables and constants.  
- Avoid magic numbers by defining constants in `object Constants`.  
- Boolean variables must use verbs (`isLoading`, `hasError`, `canDelete`).  
- Use complete words, not abbreviations (except API, URL, common short vars like i, j).  

### Functions  
- Functions < 20 instructions.  
- Function names must start with a verb.  
  - If returning boolean: use `isX`, `hasX`, `canX`.  
  - If void: use `executeX`, `saveX`.  
- Use early return to reduce nesting.  
- Prefer higher-order functions (`map`, `filter`, `reduce`) for collections.  
- Arrow functions for simple expressions (< 3 lines).  
- Named functions for non-trivial logic.  
- Use default parameter values instead of null checks.  
- Use parameter/result objects (RO-RO pattern).  
- Keep a single level of abstraction in each function.  

### Data  
- Use `data class` for models.  
- Avoid primitive obsession (wrap values).  
- Do not validate in functions, validate inside constructors or classes.  
- Prefer immutability (`val`).  

### Classes  
- Follow SOLID.  
- Prefer composition over inheritance.  
- Declare interfaces to define contracts.  
- Classes must have:  
  - < 200 instructions  
  - < 10 public methods  
  - < 10 properties  

### Exceptions  
- Use exceptions for unexpected errors.  
- Catch only to fix, add context, or rethrow.  
- Global error handler for unhandled cases.  

### Testing  
- Use Arrange-Act-Assert.  
- Clear test variable names (inputX, mockX, expectedX).  
- Unit test every public function.  
- Use mocks/fakes for dependencies.  
- Acceptance tests per module with Given-When-Then.  

---

## Specific to Android  

### Basic Principles  
- Use Clean Architecture:  
  - **UI layer** → Activities/Fragments + ViewModels (MVI).  
  - **Domain layer** → use cases + interfaces.  
  - **Data layer** → repositories + Room + network.  
  - **Service layer** → DownloadService, notifications.  
- Use Repository pattern for persistence.  
- Use MVI for state management:  
  - `sealed class` for Intents.  
  - `data class` for State.  
- Use Navigation Component for navigation.  
- Use MainActivity as NavHost.  
- Use ViewBinding to manage views.  
- Use Flow/StateFlow for reactive state.  
- Use XML + Fragments, not Jetpack Compose.  
- Use Material3 theme and components.  
- Use ConstraintLayout for layouts.  

---
# Video Downloader App — Specifications

## Features

- **F-001**: Enter URL / Search  
  - What: A box to type/paste a URL or search keyword.  
  - When: Always visible at the top of BrowserFragment.  
  - What if wrong: If not a valid URL or search term, show message **“Enter a valid link or keyword”**.  

- **F-002**: Quick Site Shortcuts  
  - What: Chips/buttons for supported sites (Facebook, Instagram, Dailymotion, etc.).  
  - When: Always visible under the search bar.  
  - What if wrong: If no site is supported, show empty state **“No supported sites available”**.  

- **F-003**: WebView with Download Detection  
  - What: Embedded browser that detects downloadable media resources.  
  - When: Always in BrowserFragment after URL loads.  
  - What if wrong: If no media found, show toast **“No downloadable media detected”**.  

- **F-004**: Site Picker  
  - What: Grid of supported sites with icons.  
  - When: Opened from navigation menu.  
  - What if wrong: If no sites, show message **“No sources available”**.  

- **F-005**: Feed View  
  - What: RecyclerView list of video thumbnails and titles.  
  - When: After choosing a supported site.  
  - What if wrong: If feed empty, show **“No videos found”**.  

- **F-006**: Video Detail  
  - What: Shows video info (title, thumbnail) + resolution options (720p, 480p, 380p) + Download button.  
  - When: After selecting a video.  
  - What if wrong: If resolution not available, fallback to lowest quality.  

- **F-007**: Downloads Manager  
  - What: Show active downloads with progress bar and history list.  
  - When: Always accessible from bottom nav.  
  - What if wrong: If no downloads, show **“No history”** + help row **“How to Download”**.  

- **F-008**: Gallery  
  - What: Grid of completed downloads (thumbnail + title).  
  - When: Accessed from bottom nav.  
  - What if wrong: If no files, show **“No downloads available”**.  

- **F-009**: DownloadService Notifications  
  - What: Foreground notification with progress + pause/resume/cancel actions.  
  - When: While downloading.  
  - What if wrong: If service crashes, restart with pending downloads.  

---

## Build Steps

- **B-001**: Create Android project and enable ViewBinding.  
- **B-002**: Build `MainActivity` with Navigation Component.  
- **B-003**: Build BrowserFragment (links F-001, F-002, F-003).  
- **B-004**: Build SitePickerFragment (links F-004).  
- **B-005**: Build FeedFragment (links F-005).  
- **B-006**: Build VideoDetailFragment (links F-006).  
- **B-007**: Build DownloadsFragment (links F-007) with Room database integration.  
- **B-008**: Build GalleryFragment (links F-008).  
- **B-009**: Implement DownloadService (links F-009) with notifications.  
- **B-010**: Add Room schema for downloads + repository layer.  
- **B-011**: Add SiteAdapter for Dailymotion and integrate with VideoRepository.  
- **B-012**: Test all error states (invalid URL, empty feed, missing resolution, empty history).  
- **B-013**: Verify SAF permissions flow (select folder, persist URI).  
- **B-014**: Run integration tests with mock video file server.  

---
