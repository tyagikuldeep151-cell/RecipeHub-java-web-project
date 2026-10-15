const grid = document.querySelector('#recipe-grid');
const modal = document.querySelector('#share');
const accountModal = document.querySelector('#account');
const detailModal = document.querySelector('#recipe-detail');
const savedKey = 'recipehub.savedRecipes';
const languageKey = 'recipehub.language';
const languageText = {
  en: {
    kitchenOnline: 'YOUR KITCHEN, ONLINE', discover: 'Discover', saved: 'Saved recipes',
    myRecipes: 'My recipes', community: 'Community', shareSecret: 'Share your secret',
    sharePrompt: "Turn your favourite dish into someone else's new tradition.",
    shareRecipe: 'Share a recipe', allRecipes: 'All recipes', language: 'Language',
    communityEyebrow: 'THE RECIPEHUB COMMUNITY', communityTitle: 'Good food brings us together.',
    communityIntro: 'Meet the cooks behind the recipes and find something worth sharing at your own table.',
    communityCooks: 'home cooks', communityRecipes: 'recipes shared', communityReviews: 'reviews shared',
    communityMeetCooks: 'MEET THE COOKS', communityNoCooks: 'Be the first to share your kitchen with the community.',
    communityCookRecipes: 'recipes shared', communityCookRegions: 'regions represented',
    communityFeature: 'A COMMUNITY FAVOURITE', communityNoFeature: 'No recipes are available to feature yet.',
    communitySharedBy: 'Shared by', communityOpenRecipe: 'Read the recipe →',
    communityLatest: 'FRESH FROM THE COMMUNITY', communityLatestTitle: 'Recently shared recipes',
    missingRecipeHeading: "Couldn't find that dish?", missingRecipeCopy: 'Add it to RecipeHub by sharing the ingredients and steps with the community.',
    missingRecipeButton: 'Add this dish to RecipeHub →', signInToSuggest: 'Sign in to share a recipe suggestion.',
    heroEyebrow: 'RECIPES FROM AROUND THE WORLD',
    heroTitle: 'A world of flavour<br><em>at your table.</em>',
    heroCopy: 'Explore recipes, family favourites, and stories shared by cooks around the world.',
    searchPlaceholder: 'Search recipes, ingredients, cuisines...', surprise: 'Surprise me with a dish',
    photoCredit: 'Photo: Wikimedia Commons', photoUnavailable: 'Dish photo not available yet',
    mainNavigation: 'Main navigation', toggleNavigation: 'Toggle navigation',
    openAccount: 'Open account', notificationLabel: 'Notifications',
    regionFilterHint: 'Filter recipes by region or country',
    regionalKitchens: 'FROM KITCHENS EVERYWHERE', sharedFood: "Food tastes better when it's shared.",
    shareNewRecipe: 'NEW RECIPE', shareTitle: 'Share something delicious.',
    shareApproval: 'Your recipe will be reviewed by our community team before it goes live.',
    recipeTitleLabel: 'Recipe title', categoryLabel: 'Category', difficultyLabel: 'Difficulty',
    regionLabel: 'Region or country', dietTagsLabel: 'Dietary tags',
    descriptionLabel: 'Short description', ingredientsLabel: 'Ingredients', instructionsLabel: 'Instructions',
    submitForReview: 'Submit for review', userSignIn: 'USER SIGN-IN',
    emailLabel: 'Email', passwordLabel: 'Password', namePlaceholder: 'Your name',
    recipeTitlePlaceholder: 'e.g. Sunday lemon cake', regionPlaceholder: 'e.g. Kerala, Italy, or your hometown',
    descriptionPlaceholder: 'What makes this recipe special?', ingredientsPlaceholder: 'One ingredient per line',
    instructionsPlaceholder: 'Tell us how to make it', languageHint: 'Choose language',
    passwordPlaceholder: 'At least 8 characters',
    regionalRecipes: 'recipes to explore', indiaLabel: 'Around the world', easy: 'Easy',
    intermediate: 'Intermediate', advanced: 'Advanced', vegan: 'Vegan',
    glutenFree: 'Gluten-free', containsDairy: 'Contains dairy', nameLabel: 'Name',
    adminSignIn: 'Admin sign-in →',
    allRegions: 'All regions', allDiets: 'All diets',
    fresh: 'FRESH FROM THE COMMUNITY', findFavourite: 'Find your next favourite',
    all: 'All', breakfast: 'Breakfast', dinner: 'Dinner', dessert: 'Dessert',
    vegetarian: 'Vegetarian', region: 'Region', dietaryPreference: 'Dietary preference',
    homeGuideEyebrow: 'A LITTLE INSPIRATION',
    homeGuideTitle: 'From “what should I cook?” to “that was delicious.”',
    homeGuideCopy: 'Find a dish for tonight, keep the recipes you love close, and pass your own favourites along.',
    homeGuideFindTitle: 'Find your next favourite',
    homeGuideFindCopy: 'Search by dish, ingredient, region, or the way you like to eat.',
    homeGuideFindAction: 'Explore the recipes →',
    homeGuideSaveTitle: 'Keep a little inspiration',
    homeGuideSaveCopy: 'Save dishes you want to make and return to them whenever you need an idea.',
    homeGuideSaveAction: 'Open saved recipes →',
    homeGuideShareTitle: 'Share what makes it special',
    homeGuideShareCopy: 'Add your recipe and the little details that make it yours.',
    homeGuideShareAction: 'Share your recipe →',
    recipes: 'recipes', savedEmpty: 'No saved recipes yet. Tap the heart on a recipe to save it.',
    noResults: 'No recipes found. Try another search or category.',
    viewRecipe: 'View recipe & reviews →', loading: 'Loading recipes…',
    loadError: 'Could not load recipes.', tryAgain: 'Try again', detail: 'Recipe details',
    ingredients: 'Ingredients', instructions: 'Detailed method', reviews: 'Reviews',
    prepStep: 'Before you begin, read the full method, measure the ingredients, and finish any chopping, rinsing, soaking, or draining. Keep everything within reach before cooking or assembling.',
    panTip: 'For even browning, heat the pan first and avoid crowding it. Cook in batches if needed, and let the first side colour before turning.',
    simmerTip: 'Keep the liquid at a gentle, steady simmer rather than a hard boil. Stir and scrape the base from time to time; add a small splash of liquid if the pan dries out.',
    ovenTip: 'Preheat the oven fully. Ovens vary, so start checking a little before the stated time and use the recipe’s colour and texture cues as your final guide.',
    doughTip: 'Cover dough while it rests so it does not dry out. Shape it with light pressure, and let it relax again if it starts springing back.',
    seafoodTip: 'Seafood cooks quickly: prawns should turn opaque and fish should flake easily. Remove it from the heat as soon as it is done to keep it tender.',
    pressureTip: 'Stay within the cooker’s fill limit, let pressure release safely, and open it only when fully depressurised. Check tenderness before continuing.',
    dessertTip: 'Use moderate heat for sweet mixtures and stir more often as they thicken. Milk and sugar can catch on the base, so lower the heat if needed.',
    assemblyTip: 'For a fresh or no-cook dish, keep prepared components cool and combine or dress them close to serving so crisp textures stay fresh.',
    finishStep: 'Taste near the end and adjust salt, spice, acidity, or sweetness a little at a time. Add the listed garnish, let the dish rest if the method calls for it, and serve at its best texture.',
    stepsUnavailable: 'Detailed cooking steps are not available yet.',
    translationNote: '',
    loadingReviews: 'Loading reviews…', noReviews: 'No reviews yet. Be the first to share what you think.',
    rating: 'Your rating', chooseRating: 'Choose a rating', review: 'Your review',
    reviewPlaceholder: 'What did you think?', postReview: 'Post review', signIn: 'Sign in',
    createAccount: 'Create an account', signOut: 'Sign out',
    accountTitle: 'Welcome to RecipeHub.',
    accountMessage: 'Sign in to share recipes, review dishes, and see your own submissions.',
    registrationTitle: 'Join the RecipeHub community.',
    registrationMessage: 'Create a free account to share recipes and review dishes.',
    registrationHint: 'Use a valid email and a password of at least 8 characters.',
    demoHint: 'Demo user: demo@recipehub.dev / password',
    createAccountButton: 'Create account', alreadyAccount: 'Already have an account? Sign in',
    signInFailed: 'Sign-in failed', registrationFailed: 'Account creation failed',
    invalidRecipe: 'That recipe is no longer available. Refresh the list and try again.',
    surpriseEmpty: 'There are no dishes to surprise you with yet.',
    categories: { Breakfast: 'Breakfast', Dinner: 'Dinner', Dessert: 'Dessert', Vegetarian: 'Vegetarian' }
  },
  hi: {
    kitchenOnline: 'आपकी रसोई, ऑनलाइन', discover: 'खोजें', saved: 'सहेजे व्यंजन',
    myRecipes: 'मेरे व्यंजन', community: 'समुदाय', shareSecret: 'अपनी खास रेसिपी साझा करें',
    sharePrompt: 'अपने पसंदीदा व्यंजन को किसी और की नई परंपरा बनाएं।',
    shareRecipe: 'रेसिपी साझा करें', allRecipes: 'सभी व्यंजन', language: 'भाषा',
    communityEyebrow: 'RECIPEHUB समुदाय', communityTitle: 'अच्छा खाना हमें जोड़ता है।',
    communityIntro: 'रेसिपी साझा करने वाले रसोइयों से मिलें और अपने घर के लिए कुछ नया खोजें।',
    communityCooks: 'घरेलू रसोइये', communityRecipes: 'साझा रेसिपी', communityReviews: 'समीक्षाएँ',
    communityMeetCooks: 'हमारे रसोइयों से मिलें', communityNoCooks: 'अपने घर की रेसिपी साझा करने वाले पहले सदस्य बनें।',
    communityCookRecipes: 'साझा रेसिपी', communityCookRegions: 'क्षेत्र',
    communityFeature: 'समुदाय की पसंद', communityNoFeature: 'अभी दिखाने के लिए कोई रेसिपी उपलब्ध नहीं है।',
    communitySharedBy: 'साझा किया', communityOpenRecipe: 'रेसिपी देखें →',
    communityLatest: 'समुदाय से ताज़ा', communityLatestTitle: 'हाल में साझा की गई रेसिपी',
    missingRecipeHeading: 'यह व्यंजन नहीं मिला?', missingRecipeCopy: 'सामग्री और विधि साझा करके इसे RecipeHub में जोड़ें।',
    missingRecipeButton: 'इस व्यंजन को RecipeHub में जोड़ें →', signInToSuggest: 'रेसिपी सुझाव साझा करने के लिए साइन इन करें।',
    heroEyebrow: 'दुनिया भर की रेसिपी',
    heroTitle: 'दुनिया भर के स्वाद<br><em>आपकी थाली में।</em>',
    heroCopy: 'दुनिया भर के पसंदीदा व्यंजन, पारिवारिक रेसिपी और रसोइयों की कहानियाँ खोजें।',
    searchPlaceholder: 'व्यंजन, सामग्री या भोजन शैली खोजें...', surprise: 'आज का खास व्यंजन सुझाएँ',
    photoCredit: 'तस्वीर: विकिमीडिया कॉमन्स', photoUnavailable: 'इस व्यंजन की तस्वीर अभी उपलब्ध नहीं है',
    mainNavigation: 'मुख्य नेविगेशन', toggleNavigation: 'मेनू खोलें या बंद करें',
    openAccount: 'खाता खोलें', notificationLabel: 'सूचनाएँ',
    regionFilterHint: 'क्षेत्र या देश के अनुसार रेसिपी चुनें',
    regionalKitchens: 'हर जगह की रसोइयों से', sharedFood: 'खाना बाँटने से और स्वादिष्ट लगता है।',
    shareNewRecipe: 'नई रेसिपी', shareTitle: 'अपनी स्वादिष्ट रेसिपी साझा करें।',
    shareApproval: 'रेसिपी प्रकाशित होने से पहले हमारी टीम इसकी समीक्षा करेगी।',
    recipeTitleLabel: 'रेसिपी का नाम', categoryLabel: 'श्रेणी', difficultyLabel: 'कठिनाई',
    regionLabel: 'क्षेत्र या देश', dietTagsLabel: 'खान-पान के विकल्प',
    descriptionLabel: 'छोटा परिचय', ingredientsLabel: 'सामग्री', instructionsLabel: 'बनाने की विधि',
    submitForReview: 'समीक्षा के लिए भेजें', userSignIn: 'यूज़र साइन-इन',
    emailLabel: 'ईमेल', passwordLabel: 'पासवर्ड', namePlaceholder: 'आपका नाम',
    recipeTitlePlaceholder: 'जैसे: रविवार का लेमन केक', regionPlaceholder: 'जैसे: केरल, इटली या आपका शहर',
    descriptionPlaceholder: 'इस रेसिपी की खास बात क्या है?', ingredientsPlaceholder: 'हर सामग्री अलग पंक्ति में लिखें',
    instructionsPlaceholder: 'बनाने का तरीका लिखें', languageHint: 'भाषा चुनें',
    passwordPlaceholder: 'कम से कम 8 अक्षर',
    regionalRecipes: 'रेसिपी देखने के लिए', indiaLabel: 'दुनिया भर से', easy: 'आसान',
    intermediate: 'मध्यम', advanced: 'थोड़ी मुश्किल', vegan: 'वीगन',
    glutenFree: 'ग्लूटेन-फ्री', containsDairy: 'डेयरी शामिल', nameLabel: 'नाम',
    adminSignIn: 'एडमिन साइन-इन →',
    allRegions: 'सभी राज्य और क्षेत्र', allDiets: 'सभी विकल्प',
    fresh: 'समुदाय की ताज़ा रेसिपी', findFavourite: 'अपना अगला पसंदीदा व्यंजन खोजें',
    all: 'सभी', breakfast: 'नाश्ता', dinner: 'रात का खाना', dessert: 'मिठाई',
    vegetarian: 'शाकाहारी', region: 'राज्य या क्षेत्र', dietaryPreference: 'खान-पान की पसंद',
    homeGuideEyebrow: 'थोड़ी सी प्रेरणा',
    homeGuideTitle: '“आज क्या बनाऊँ?” से “वाह, कितना स्वादिष्ट!” तक।',
    homeGuideCopy: 'आज के लिए कोई व्यंजन खोजें, पसंदीदा रेसिपी सहेजें और अपनी खास रेसिपी दूसरों के साथ बाँटें।',
    homeGuideFindTitle: 'अपना अगला पसंदीदा व्यंजन खोजें',
    homeGuideFindCopy: 'व्यंजन, सामग्री, क्षेत्र या अपनी पसंद के अनुसार खोजें।',
    homeGuideFindAction: 'रेसिपी देखें →',
    homeGuideSaveTitle: 'प्रेरणा सहेजकर रखें',
    homeGuideSaveCopy: 'बनाने के लिए व्यंजन सहेजें और अगली बार वहीं से शुरू करें।',
    homeGuideSaveAction: 'सहेजी रेसिपी खोलें →',
    homeGuideShareTitle: 'अपनी खासियत साझा करें',
    homeGuideShareCopy: 'अपनी रेसिपी और उसे खास बनाने वाली छोटी बातें जोड़ें।',
    homeGuideShareAction: 'अपनी रेसिपी साझा करें →',
    recipes: 'व्यंजन', savedEmpty: 'अभी कोई व्यंजन सहेजा नहीं है। सहेजने के लिए दिल का निशान दबाएँ।',
    noResults: 'कोई व्यंजन नहीं मिला। दूसरी खोज या श्रेणी आज़माएँ।',
    viewRecipe: 'रेसिपी और समीक्षाएँ देखें →', loading: 'व्यंजन लोड हो रहे हैं…',
    loadError: 'व्यंजन लोड नहीं हो सके।', tryAgain: 'फिर कोशिश करें', detail: 'रेसिपी विवरण',
    ingredients: 'सामग्री', instructions: 'विस्तृत विधि', reviews: 'समीक्षाएँ',
    prepStep: 'शुरू करने से पहले पूरी विधि पढ़ें। Ingredients नापें, chopping, rinsing, soaking या draining पूरी करें और सब पास रखें। फिर cooking या assembling शुरू करें।',
    panTip: 'अच्छे रंग और even browning के लिए pan पहले गरम करें और उसमें बहुत सारी चीज़ें एक साथ न डालें। ज़रूरत हो तो batches में पकाएँ और पलटने से पहले पहली side को रंग आने दें।',
    simmerTip: 'Liquid को तेज़ उबाल के बजाय हल्के और steady simmer पर रखें। बीच-बीच में चलाकर pan का base खुरचें; pan सूखने लगे तो थोड़ा liquid डालें।',
    ovenTip: 'Oven को पूरी तरह preheat करें। हर oven अलग होता है, इसलिए बताए समय से थोड़ा पहले जाँचें और रंग व texture देखकर तय करें कि dish तैयार है या नहीं।',
    doughTip: 'Rest करते समय dough को ढककर रखें ताकि वह सूखे नहीं। हल्के हाथ से shape करें; dough वापस सिकुड़ने लगे तो उसे थोड़ी देर आराम दें।',
    seafoodTip: 'Seafood जल्दी पकता है: prawns opaque हो जाएँ और fish आसानी से flake होने लगे तो तैयार है। नरम रखने के लिए पकते ही heat से हटा दें।',
    pressureTip: 'Pressure cooker की fill limit का ध्यान रखें। Pressure को सुरक्षित तरीके से पूरी तरह निकलने दें; उसके बाद ही खोलें और आगे बढ़ने से पहले tenderness जाँचें।',
    dessertTip: 'मीठी चीज़ों को मध्यम आँच पर पकाएँ और गाढ़ा होते समय ज़्यादा चलाएँ। दूध और चीनी नीचे लग सकते हैं, इसलिए ज़रूरत हो तो आँच कम करें।',
    assemblyTip: 'Fresh या बिना पकने वाली dish के लिए तैयार ingredients ठंडे रखें और परोसने के करीब ही मिलाएँ या dressing डालें, ताकि crisp texture बना रहे।',
    finishStep: 'अंत में चखें और नमक, मसाला, खटास या मिठास थोड़ा-थोड़ा करके संतुलित करें। दी गई garnish डालें, विधि में कहा हो तो कुछ देर रखें और सही texture पर परोसें।',
    stepsUnavailable: 'बनाने के विस्तृत चरण अभी उपलब्ध नहीं हैं।',
    translationNote: 'आसान हिन्दी/हिंग्लिश में — कुछ recipe और cooking terms English में रखे गए हैं।',
    loadingReviews: 'समीक्षाएँ लोड हो रही हैं…', noReviews: 'अभी कोई समीक्षा नहीं। अपनी राय सबसे पहले साझा करें।',
    rating: 'आपकी रेटिंग', chooseRating: 'रेटिंग चुनें', review: 'आपकी समीक्षा',
    reviewPlaceholder: 'आपको यह कैसा लगा?', postReview: 'समीक्षा भेजें', signIn: 'साइन इन',
    createAccount: 'खाता बनाएँ', signOut: 'साइन आउट',
    accountTitle: 'RecipeHub में आपका स्वागत है।',
    accountMessage: 'रेसिपी साझा करने, समीक्षा लिखने और अपनी पोस्ट देखने के लिए साइन इन करें।',
    registrationTitle: 'RecipeHub समुदाय से जुड़ें।',
    registrationMessage: 'रेसिपी साझा करने और व्यंजनों की समीक्षा करने के लिए मुफ्त खाता बनाएँ।',
    registrationHint: 'मान्य ईमेल और कम से कम 8 अक्षरों का पासवर्ड दर्ज करें।',
    demoHint: 'डेमो यूज़र: demo@recipehub.dev / password',
    createAccountButton: 'खाता बनाएँ', alreadyAccount: 'पहले से खाता है? साइन इन करें',
    signInFailed: 'साइन इन विफल', registrationFailed: 'खाता नहीं बन सका',
    invalidRecipe: 'यह व्यंजन अब उपलब्ध नहीं है। सूची रीफ़्रेश करके फिर कोशिश करें।',
    surpriseEmpty: 'अभी सुझाने के लिए कोई व्यंजन नहीं है।',
    categories: { Breakfast: 'नाश्ता', Dinner: 'रात का खाना', Dessert: 'मिठाई', Vegetarian: 'शाकाहारी' }
  }
};

function openRecipeSubmission(suggestedTitle = '') {
  if (!user) {
    pendingRecipeTitle = suggestedTitle;
    openAccount();
    return;
  }
  if (!suggestedTitle) {
    const form = document.querySelector('#recipe-form');
    form.reset();
    delete form.dataset.recipeId;
    document.querySelector('#share-title').textContent = t('shareTitle');
    document.querySelector('#recipe-form [type="submit"]').firstChild.textContent = `${t('submitForReview')} `;
  }
  if (suggestedTitle) {
    document.querySelector('#recipe-form [name="title"]').value = suggestedTitle;
  }
  modal.classList.remove('hidden');
}

let recipes = [];
let category = 'all';
let region = 'all';
let diet = 'all';
let view = 'discover';
let query = '';
let user = null;
let authMode = 'login';
let currentLanguage = localStorage.getItem(languageKey) === 'hi' ? 'hi' : 'en';
let selectedRecipeId = null;
let searchTimer;
let recipeLoadToken = 0;
let myRecipesQuery = '';
let pendingRecipeTitle = null;
let pendingRecipeDraft = null;
let imageGalleryToken = 0;
let userReviews = [];

function t(key) {
  return languageText[currentLanguage][key] || languageText.en[key] || key;
}

function renderCommunity() {
  const cooksById = new Map();
  recipes.forEach(recipe => {
    const id = String(recipe.authorId ?? recipe.authorName ?? 'cook');
    const cook = cooksById.get(id) || {
      name: recipe.authorName || t('community'),
      recipes: 0,
      reviews: 0,
      ratingTotal: 0,
      regions: new Set()
    };
    const reviewCount = Number(recipe.reviewCount) || 0;
    cook.recipes += 1;
    cook.reviews += reviewCount;
    cook.ratingTotal += (Number(recipe.rating) || 0) * reviewCount;
    if (recipe.region) cook.regions.add(recipe.region);
    cooksById.set(id, cook);
  });

  const cooks = [...cooksById.values()].sort((first, second) =>
    second.recipes - first.recipes || second.reviews - first.reviews || first.name.localeCompare(second.name));
  const totalReviews = cooks.reduce((sum, cook) => sum + cook.reviews, 0);
  document.querySelector('#community-cook-count').textContent = String(cooks.length);
  document.querySelector('#community-recipe-count').textContent = String(recipes.length);
  document.querySelector('#community-review-count').textContent = String(totalReviews);
  document.querySelector('#community-cooks').innerHTML = cooks.slice(0, 5).map(cook => {
    const initials = cook.name.split(/\s+/).slice(0, 2).map(part => part.charAt(0)).join('').toUpperCase();
    const average = cook.reviews ? (cook.ratingTotal / cook.reviews).toFixed(1) : null;
    return `<article class="community-cook">
      <span class="community-avatar" aria-hidden="true">${escapeHtml(initials)}</span>
      <div class="community-cook-details"><strong>${escapeHtml(cook.name)}</strong>
        <span>${cook.recipes} ${escapeHtml(t('communityCookRecipes'))}</span></div>
      <span class="community-cook-meta">${cook.regions.size} ${escapeHtml(t('communityCookRegions'))}${average ? ` · ★ ${average}` : ''}</span>
    </article>`;
  }).join('') || `<p class="muted community-empty">${escapeHtml(t('communityNoCooks'))}</p>`;

  const featured = [...recipes].sort((first, second) =>
    (Number(second.reviewCount) || 0) - (Number(first.reviewCount) || 0)
      || (Number(second.rating) || 0) - (Number(first.rating) || 0))[0];
  document.querySelector('#community-feature').innerHTML = featured
    ? `<p class="eyebrow">${escapeHtml(t('communityFeature'))}</p>
      <h2>${escapeHtml(featured.title)}</h2>
      <p>${escapeHtml(recipeDescription(featured.description))}</p>
      <div class="community-feature-meta"><span>★ ${Number(featured.rating) ? Number(featured.rating).toFixed(1) : 'New'}</span>
        <span>${escapeHtml(t('communitySharedBy'))} ${escapeHtml(featured.authorName || t('community'))}</span></div>
      <button class="community-feature-link" type="button" data-community-recipe="${featured.id}">${escapeHtml(t('communityOpenRecipe'))}</button>`
    : `<p class="eyebrow">${escapeHtml(t('communityFeature'))}</p><p>${escapeHtml(t('communityNoFeature'))}</p>`;
}

function applyLanguage(language) {
  currentLanguage = language === 'hi' ? 'hi' : 'en';
  localStorage.setItem(languageKey, currentLanguage);
  document.documentElement.lang = currentLanguage;
  document.querySelector('#language-select').value = currentLanguage;
  document.querySelectorAll('[data-i18n]').forEach(element => {
    const translation = t(element.dataset.i18n);
    if (element.dataset.i18n === 'heroTitle') element.innerHTML = translation;
    else element.textContent = translation;
  });
  document.querySelectorAll('[data-i18n-placeholder]').forEach(element => {
    element.placeholder = t(element.dataset.i18nPlaceholder);
  });
  document.querySelectorAll('option[data-i18n]').forEach(element => {
    element.textContent = t(element.dataset.i18n);
  });
  document.querySelectorAll('[data-i18n-aria-label]').forEach(element => {
    element.setAttribute('aria-label', t(element.dataset.i18nAriaLabel));
  });
  document.querySelectorAll('#region-filter option:not([data-i18n])').forEach(option => {
    const english = option.dataset.english || option.textContent;
    option.dataset.english = english;
    option.value = english;
    option.textContent = currentLanguage === 'hi' ? regionsHi[english] || english : english;
  });
  document.querySelectorAll('#diet-filter option:not([data-i18n])').forEach(option => {
    const english = option.dataset.english || option.textContent;
    option.dataset.english = english;
    option.value = english;
    option.textContent = currentLanguage === 'hi' ? dietaryLabelsHi[english] || english : english;
  });
  document.querySelector('#logout').textContent = t('signOut');
  document.querySelector('#account-mode-toggle').textContent = authMode === 'register'
    ? t('alreadyAccount')
    : t('createAccount');
  updateViewTitle();
  render();
  if (selectedRecipeId && !detailModal.classList.contains('hidden')) openRecipe(selectedRecipeId);
}

function escapeHtml(value) {
  return String(value ?? '').replace(/[&<>"']/g, character => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#039;'
  })[character]);
}

const cookingTermsHi = {
  'according to the packet': 'packet par diye nirdesh ke anusaar',
  'until cooked through': 'poori tarah pakne tak',
  'until the water runs clear': 'jab tak paani saaf na dikhe',
  'until golden': 'golden hone tak',
  'until fragrant': 'khushboo aane tak',
  'until tender': 'narm hone tak',
  'until crisp': 'kurkura hone tak',
  'until soft': 'narm hone tak',
  'until set': 'jamne tak',
  'set aside': 'alag rakh dein',
  'stir through': 'achhi tarah mila dein',
  'stir in': 'milayein',
  'cover and simmer': 'dhak kar dheemi aanch par pakaayein',
  'cook until': 'pakaayein jab tak',
  'serve with': 'ke saath parosein',
  'finish with': 'aakhir mein daalein',
  'fold in': 'halke se milayein',
  'pour over': 'upar se daalein',
  'heat the oven': 'oven garam karein',
  'preheat the oven': 'oven pehle se garam karein',
  'black pepper': 'kali mirch',
  'spring onion': 'hara pyaaz',
  'green chillies': 'hari mirch',
  'curry leaves': 'kadi patta',
  'mustard seeds': 'rai',
  'cumin seeds': 'jeera',
  'rice flour': 'chawal ka aata',
  'wheat flour': 'gehun ka aata',
  'chickpeas': 'chhole',
  'chickpea': 'chana',
  'potatoes': 'aloo',
  'potato': 'aloo',
  'tomatoes': 'tamatar',
  'tomato': 'tamatar',
  'onions': 'pyaaz',
  'onion': 'pyaaz',
  'garlic': 'lahsun',
  'ginger': 'adrak',
  'coriander': 'dhaniya',
  'turmeric': 'haldi',
  'cinnamon': 'dalchini',
  'cardamom': 'elaichi',
  'coconut': 'naariyal',
  'lemon': 'nimbu',
  'lime': 'nimbu',
  'yoghurt': 'dahi',
  'yogurt': 'dahi',
  'milk': 'doodh',
  'sugar': 'chini',
  'salt': 'namak',
  'water': 'paani',
  'oil': 'tel',
  'butter': 'makhan',
  'flour': 'aata',
  'rice': 'chawal',
  'chicken': 'chicken',
  'fish': 'machhli',
  'egg': 'anda',
  'eggs': 'ande',
  'add': 'daalein',
  'mix': 'milayein',
  'stir': 'chalate rahein',
  'whisk': 'achhi tarah phentein',
  'blend': 'pees lein',
  'drain': 'paani nikaal dein',
  'rinse': 'dho lein',
  'soak': 'bhigo dein',
  'simmer': 'dheemi aanch par pakaayein',
  'boil': 'ubaalein',
  'heat': 'garam karein',
  'cook': 'pakaayein',
  'fry': 'talein',
  'bake': 'bake karein',
  'roast': 'bhunein',
  'chop': 'kaat lein',
  'slice': 'patla kaat lein',
  'season': 'namak-masale milayein',
  'sprinkle': 'upar se chhidkein',
  'serve': 'parosein',
  'rest': 'thodi der rakh dein',
  'cool': 'thanda hone dein',
  'then': 'phir',
  'until': 'jab tak',
  'gently': 'dheere se',
  'lightly': 'halka sa',
  'tender': 'narm',
  'golden': 'sunahara',
  'crisp': 'kurkura',
  'minutes': 'minute'
};

const regionsHi = {
  'Andhra Pradesh': 'आंध्र प्रदेश', 'Arunachal Pradesh': 'अरुणाचल प्रदेश', Assam: 'असम',
  Bihar: 'बिहार', Chhattisgarh: 'छत्तीसगढ़', Goa: 'गोवा', Gujarat: 'गुजरात',
  Haryana: 'हरियाणा', 'Himachal Pradesh': 'हिमाचल प्रदेश', Jharkhand: 'झारखंड',
  Karnataka: 'कर्नाटक', Kerala: 'केरल', 'Madhya Pradesh': 'मध्य प्रदेश',
  Maharashtra: 'महाराष्ट्र', Manipur: 'मणिपुर', Meghalaya: 'मेघालय', Mizoram: 'मिज़ोरम',
  Nagaland: 'नागालैंड', Odisha: 'ओडिशा', Punjab: 'पंजाब', Rajasthan: 'राजस्थान',
  Sikkim: 'सिक्किम', 'Tamil Nadu': 'तमिलनाडु', Telangana: 'तेलंगाना', Tripura: 'त्रिपुरा',
  'Uttar Pradesh': 'उत्तर प्रदेश', Uttarakhand: 'उत्तराखंड', 'West Bengal': 'पश्चिम बंगाल',
  'Andaman and Nicobar Islands': 'अंडमान और निकोबार द्वीपसमूह', Chandigarh: 'चंडीगढ़',
  'Dadra and Nagar Haveli and Daman and Diu': 'दादरा और नगर हवेली तथा दमन और दीव',
  Delhi: 'दिल्ली', 'Jammu and Kashmir': 'जम्मू और कश्मीर', Ladakh: 'लद्दाख',
  Lakshadweep: 'लक्षद्वीप', Puducherry: 'पुदुचेरी', 'North India': 'उत्तर भारत'
};

const dietaryLabelsHi = {
  Vegetarian: 'शाकाहारी', Vegan: 'वीगन', 'Gluten-free': 'ग्लूटेन-फ्री',
  'Contains dairy': 'डेयरी शामिल', 'Contains fish': 'मछली शामिल', 'Contains soy': 'सोया शामिल'
};

const foodTermsHi = {
  'corn tortillas': 'makke ki tortillas', 'ground cumin': 'pisa hua jeera',
  'mixed vegetables': 'mili-juli sabziyaan', 'fresh leafy greens': 'taazi hari sabzi',
  'ginger-garlic paste': 'adrak-lahsun ka paste', 'tomato puree': 'tamatar ki puree',
  'rice flour': 'chawal ka aata', 'whole-wheat flour': 'gehun ka aata',
  'black urad dal': 'sabut urad dal', 'kidney beans': 'rajma',
  'black pepper': 'kali mirch', 'spring onion': 'hara pyaaz',
  'green chillies': 'hari mirch', 'curry leaves': 'kadi patta',
  'mustard seeds': 'rai', 'cumin seeds': 'jeera',
  'wheat flour': 'gehun ka aata', 'chickpeas': 'chhole', chickpea: 'chana',
  potatoes: 'aloo', potato: 'aloo', tomatoes: 'tamatar', tomato: 'tamatar',
  onions: 'pyaaz', onion: 'pyaaz', garlic: 'lahsun', ginger: 'adrak',
  coriander: 'dhaniya', turmeric: 'haldi', cinnamon: 'dalchini',
  cardamom: 'elaichi', coconut: 'naariyal', lemon: 'nimbu', lime: 'nimbu',
  yoghurt: 'dahi', yogurt: 'dahi', milk: 'doodh', sugar: 'chini',
  salt: 'namak', water: 'paani', oil: 'tel', butter: 'makhan', flour: 'aata',
  rice: 'chawal', chicken: 'chicken', fish: 'machhli', egg: 'anda', eggs: 'ande',
  fresh: 'taaza', chopped: 'kata hua', sliced: 'kata hua', diced: 'baarik kata hua',
  ground: 'pisa hua', small: 'chhoti', large: 'badi', hot: 'garam',
  'dry pan': 'bina tel ka pan', skillet: 'pan', 'cooked through': 'andar tak paka hua',
  browned: 'brown', 'squeeze of': 'thoda sa', peanuts: 'moongfali',
  cashews: 'kaju', chilli: 'mirch', chillies: 'mirch', cream: 'cream',
  jaggery: 'gud', poha: 'poha', briefly: 'halka sa', finely: 'baarik',
  thick: 'mota', roasted: 'bhuni hui', soft: 'naram', spiced: 'masaledaar',
  meat: 'meat', batter: 'ghol', dough: 'aata', fragrant: 'khushbudar',
  crumbly: 'dardara', warm: 'garam', tender: 'naram', golden: 'sunahara',
  lentils: 'dal', vegetables: 'sabziyaan', noodles: 'noodles',
  'five minutes': '5 minute', 'ten minutes': '10 minute', 'twenty minutes': '20 minute',
  'thirty minutes': '30 minute', 'eight to ten minutes': '8-10 minute',
  tbsp: 'bada chamach', tsp: 'chhota chamach'
};

function cookingText(value) {
  if (currentLanguage !== 'hi') return String(value ?? '');
  return Object.entries(cookingTermsHi)
    .sort(([first], [second]) => second.length - first.length)
    .reduce((text, [english, hindi]) =>
      text.replace(new RegExp(`\\b${english.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')}\\b`, 'gi'), hindi),
    String(value ?? ''));
}

function foodText(value) {
  return Object.entries(foodTermsHi)
    .sort(([first], [second]) => second.length - first.length)
    .reduce((text, [english, hindi]) =>
      text.replace(new RegExp(`\\b${english.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')}\\b`, 'gi'), hindi),
    String(value ?? ''))
    .replace(/\b(the|a|an)\s+/gi, '')
    .replace(/\beach\b/gi, 'har')
    .replace(/\band\b/gi, 'aur')
    .replace(/\bor\b/gi, 'ya');
}

function translateInstructionStep(value) {
  const step = value.trim().replace(/^\d+[\s)]*/, '').replace(/[.!?]+$/, '');
  let match = step.match(/^season the (.+?) with (.+)$/i);
  if (match) return `${foodText(match[1])} mein ${foodText(match[2])} mila kar season karein.`;
  match = step.match(/^rinse (.+?) briefly$/i);
  if (match) return `${foodText(match[1])} ko halka sa dho lein.`;
  match = step.match(/^warm the (.+?) in a (.+)$/i);
  if (match) return `${foodText(match[1])} ko ${foodText(match[2]).replace(/^bina tel ka /, 'bina tel wale ')} mein garam karein.`;
  match = step.match(/^rest for (.+)$/i);
  if (match) return `${foodText(match[1])} tak rakh dein.`;
  match = step.match(/^(?:cook|simmer|roast|boil|sear) in (.+?) until (.+)$/i);
  if (match) return `${foodText(match[1])} mein pakaayein, jab tak ${foodText(match[2])} na ho.`;
  match = step.match(/^(?:cook|simmer|roast|boil|sear) (.+?) until (.+)$/i);
  if (match) return `${foodText(match[1])} ko ${foodText(match[2])} hone tak pakaayein.`;
  match = step.match(/^(?:cook|simmer|fry|bake|roast|boil|sear) until (.+)$/i);
  if (match) return `${foodText(match[1])} hone tak pakaayein.`;
  match = step.match(/^(?:heat|warm|preheat) (.+)$/i);
  if (match) return `${foodText(match[1])} garam karein.`;
  match = step.match(/^(?:rinse|wash) (.+)$/i);
  if (match) return `${foodText(match[1])} ko dho lein.`;
  match = step.match(/^soak (.+)$/i);
  if (match) return `${foodText(match[1])} ko bhigo dein.`;
  match = step.match(/^(?:stir in|fold in|mix in) (.+?) until (.+)$/i);
  if (match) return `${foodText(match[1])} ko ${foodText(match[2])} hone tak chalaayein.`;
  match = step.match(/^(?:then )?(?:stir in|fold in|mix in|add) (.+?) to (.+)$/i);
  if (match) return `${foodText(match[2])} mein ${foodText(match[1])} daalein.`;
  match = step.match(/^(?:stir in|fold in|mix in) (.+?) until (.+)$/i);
  if (match) return `${foodText(match[1])} ko ${foodText(match[2])} hone tak chalaayein.`;
  match = step.match(/^(?:then )?(?:stir in|fold in|mix in|add) (.+)$/i);
  if (match) return `${foodText(match[1])} milaayein.`;
  match = step.match(/^mix (.+?) with (.+)$/i);
  if (match) return `${foodText(match[1])} ko ${foodText(match[2])} ke saath mila lein.`;
  match = step.match(/^mix (.+?) into (.+)$/i);
  if (match) return `${foodText(match[1])} ko ${foodText(match[2])} mein mila lein.`;
  match = step.match(/^(?:then )?serve (.+?) with (.+)$/i);
  if (match) return `${foodText(match[1])} ko ${foodText(match[2])} ke saath parosein.`;
  match = step.match(/^(?:then )?finish with (.+)$/i);
  if (match) return `Aakhir mein ${foodText(match[1])} daalein.`;
  match = step.match(/^fill each (.+?) and top with (.+)$/i);
  if (match) return `Har ${foodText(match[1])} mein filling bharein aur upar se ${foodText(match[2])} daalein.`;
  match = step.match(/^(?:then )?add (.+)$/i);
  if (match) return `${foodText(match[1])} daalein.`;
  match = step.match(/^stir (.+)$/i);
  if (match) return `${foodText(match[1])} ko chalate rahein.`;
  match = step.match(/^brown (.+?) in (.+)$/i);
  if (match) return `${foodText(match[2])} mein ${foodText(match[1])} ko bhunein.`;
  match = step.match(/^blend (.+)$/i);
  if (match) return `${foodText(match[1])} ko pees lein.`;
  match = step.match(/^(?:grind|blend) (.+?) (?:with|until) (.+?)(?: to| until) (?:a )?(.+)$/i);
  if (match) return `${foodText(match[1])} aur ${foodText(match[2])} ko pees kar ${foodText(match[3])} bana lein.`;
  match = step.match(/^whisk (.+)$/i);
  if (match) return `${foodText(match[1])} ko achhi tarah phentein.`;
  match = step.match(/^whisk (.+?) into (.+)$/i);
  if (match) return `${foodText(match[1])} ko ${foodText(match[2])} mein achhi tarah phentein.`;
  match = step.match(/^steam (.+?) for (.+)$/i);
  if (match) return `${foodText(match[1])} ko ${foodText(match[2])} tak steam karein.`;
  match = step.match(/^steam for (.+?) until (.+)$/i);
  if (match) return `${foodText(match[1])} tak steam karein, jab tak ${foodText(match[2])}.`;
  match = step.match(/^fry (.+?) until (.+)$/i);
  if (match) return `${foodText(match[1])} ko ${foodText(match[2])} hone tak talein.`;
  match = step.match(/^bake (.+?) at (.+?) until (.+)$/i);
  if (match) return `${foodText(match[1])} ko ${foodText(match[2])} par bake karein, jab tak ${foodText(match[3])}.`;
  match = step.match(/^bake at (.+?) until (.+)$/i);
  if (match) return `${foodText(match[1])} par bake karein, jab tak ${foodText(match[2])}.`;
  match = step.match(/^sprinkle (.+)$/i);
  if (match) return `${foodText(match[1])} upar se chhidkein.`;
  match = step.match(/^pour (.+?) over (.+)$/i);
  if (match) return `${foodText(match[2])} ke upar ${foodText(match[1])} daalein.`;
  match = step.match(/^garnish with (.+)$/i);
  if (match) return `${foodText(match[1])} se sajaayein.`;
  match = step.match(/^dissolve (.+?) in (.+)$/i);
  if (match) return `${foodText(match[2])} mein ${foodText(match[1])} gholein.`;
  match = step.match(/^melt (.+)$/i);
  if (match) return `${foodText(match[1])} pighla lein.`;
  match = step.match(/^cut (.+?) into (.+)$/i);
  if (match) return `${foodText(match[1])} ko ${foodText(match[2])} aakaar mein kaat lein.`;
  match = step.match(/^shape (.+?) into (.+)$/i);
  if (match) return `${foodText(match[1])} ko ${foodText(match[2])} aakaar dein.`;
  match = step.match(/^(?:temper|crackle) (.+?)(?: in (.+))?$/i);
  if (match) return `${match[2] ? `${foodText(match[2])} mein ` : ''}${foodText(match[1])} chhonk lein.`;
  match = step.match(/^drain(?: the)?(?: (.+))?$/i);
  if (match) return `${match[1] ? `${foodText(match[1])} ka ` : ''}paani nikaal dein.`;
  match = step.match(/^marinate (.+?) with (.+?)(?: for (.+))?$/i);
  if (match) return `${foodText(match[1])} ko ${foodText(match[2])}${match[3] ? ` ${foodText(match[3])} ke liye` : ''} marinate karein.`;
  match = step.match(/^knead (.+?) with (.+?)(?: into (.+))?$/i);
  if (match) return `${foodText(match[1])} ko ${foodText(match[2])} ke saath gundh lein${match[3] ? ` aur ${foodText(match[3])} bana lein` : ''}.`;
  match = step.match(/^simmer (.+?) (?:in|with) (.+?)(?: until (.+))?$/i);
  if (match) return `${foodText(match[1])} ko ${foodText(match[2])} mein dheemi aanch par pakaayein${match[3] ? `, jab tak ${foodText(match[3])}` : ''}.`;
  match = step.match(/^saute (.+)$/i);
  if (match) return `${foodText(match[1])} ko halka bhunein.`;
  match = step.match(/^cover and cook (.+)$/i);
  if (match) return `${foodText(match[1])} ko dhak kar pakaayein.`;
  match = step.match(/^spread (.+?) on (.+)$/i);
  if (match) return `${foodText(match[2])} par ${foodText(match[1])} phailaayein.`;
  match = step.match(/^roll (.+?) (?:thin|out|into) (.+)?$/i);
  if (match) return `${foodText(match[1])} ko bel lein${match[2] ? ` aur ${foodText(match[2])} bana lein` : ''}.`;
  match = step.match(/^let (.+?) cool$/i);
  if (match) return `${foodText(match[1])} ko thanda hone dein.`;
  return foodText(step) + '.';
}

function translateInstructions(items) {
  if (currentLanguage !== 'hi') return items;
  return items.flatMap(item => item
    .replace(/,\s*then\b/gi, '. Then')
    .replace(/,\s*(?=(?:then )?(?:drain|rest|add|stir|fold|serve|cook|return|finish|season|spread|cover|pour|brown|heat|fry|bake|roast|boil|mix|whisk|blend|shape|roll|cut|leave|cool|crackle|temper|saute)\b)/gi, '. ')
    .replace(/\s+and\s+(?=(?:then )?(?:drain|rest|add|stir|fold|serve|cook|return|finish|season|spread|cover|pour|brown|heat|fry|bake|roast|boil|mix|whisk|blend|shape|roll|cut|leave|cool|crackle|temper|saute)\b)/gi, '. ')
    .split(/[.;]\s*/)
    .map(step => step.trim())
    .filter(Boolean)
    .map(translateInstructionStep)
    .map(step => step.charAt(0).toUpperCase() + step.slice(1)));
}

function buildDetailedInstructions(recipe) {
  const rawInstructions = String(recipe.instructions || '').trim();
  const sourceSteps = rawInstructions
    .split(/\r?\n+/)
    .flatMap(line => (line.match(/[^.!?]+[.!?]?/g) || [line]).flatMap(sentence => sentence.split(/;\s+/)))
    .map(step => step.trim().replace(/^[\d.)\s-]+/, '').replace(/[.!?;,\s]+$/, ''))
    .filter(Boolean);
  const methodSteps = currentLanguage === 'hi'
    ? translateInstructions(sourceSteps)
    : sourceSteps.map(step => `${step}.`);
  const context = [recipe.title, recipe.category, recipe.ingredients, rawInstructions].join(' ').toLowerCase();
  const tips = [];
  const usesPressureCooker = /\bpressure[- ]cook(?:er|ing)?\b/.test(context);

  if (usesPressureCooker) tips.push(t('pressureTip'));
  if (/\b(?:fish|prawn|prawns|shrimp|seafood|salmon|rohu|katla|tuna|cod)\b/.test(context)) {
    tips.push(t('seafoodTip'));
  }
  if (/\b(?:bake|baking|oven)\b/.test(context)) {
    tips.push(t('ovenTip'));
  } else if (/\b(?:dough|knead|proof|laminate)\b/.test(context)) {
    tips.push(t('doughTip'));
  }
  if (/\b(?:fry|frying|sear|brown|toast|roast|temper|crackle|saute|sauté)\b/.test(context)) {
    tips.push(t('panTip'));
  }
  if (!usesPressureCooker && /\b(?:simmer|boil|reduce)\b/.test(context)) {
    tips.push(t('simmerTip'));
  }
  if (recipe.category === 'Dessert') {
    tips.push(t('dessertTip'));
  }
  if (!tips.length) {
    tips.push(t('assemblyTip'));
  }

  return [t('prepStep'), ...methodSteps, ...tips, t('finishStep')];
}

function setDishGallerySlide(gallery, index) {
  const images = gallery.images;
  if (!images.length) return;
  gallery.index = (index + images.length) % images.length;
  const image = images[gallery.index];
  const frame = gallery.element.querySelector('.dish-gallery-frame');
  const photo = frame.querySelector('img');
  const credit = gallery.element.querySelector('.dish-gallery-credit');
  photo.src = image.url;
  photo.alt = `${gallery.title} — ${image.label}`;
  credit.href = image.source;
  credit.textContent = `Photo ${gallery.index + 1} of ${images.length} · ${image.source.includes('wikimedia.org') ? 'Wikimedia Commons' : 'Photo source'}`;
  frame.querySelector('.dish-gallery-caption').textContent = image.label;
  frame.querySelector('.dish-gallery-count').textContent = `${gallery.index + 1} / ${images.length}`;
  gallery.element.querySelectorAll('[data-gallery-direction]').forEach(button => {
    button.classList.toggle('hidden', images.length < 2);
  });
  gallery.element.querySelector('.dish-gallery-dots').innerHTML = images.map((_, dotIndex) =>
    `<button class="dish-gallery-dot${dotIndex === gallery.index ? ' active' : ''}" type="button" data-gallery-index="${dotIndex}" aria-label="Show image ${dotIndex + 1}"></button>`
  ).join('');
}

async function loadDishGallery(recipe, detail) {
  const token = ++imageGalleryToken;
  const frame = detail.querySelector('.dish-gallery-frame');
  const status = detail.querySelector('.dish-gallery-status');
  if (!frame || !status) return;
  const gallery = {
    element: detail,
    title: recipe.title,
    index: 0,
    images: []
  };
  const firstImage = /^https:\/\//i.test(recipe.imageUrl || '') ? recipe.imageUrl : '';
  if (firstImage) {
    gallery.images.push({
      url: firstImage,
      source: /^https:\/\/commons\.wikimedia\.org\//i.test(recipe.imageSource || '')
        ? recipe.imageSource
        : firstImage,
      label: recipe.title
    });
  }
  setDishGallerySlide(gallery, 0);
  const updateButtons = (direction, amount) => {
    const button = detail.querySelector(`[data-gallery-direction="${direction}"]`);
    button?.addEventListener('click', () => setDishGallerySlide(gallery, gallery.index + amount));
  };
  updateButtons('previous', -1);
  updateButtons('next', 1);
  detail.querySelector('.dish-gallery-dots')?.addEventListener('click', event => {
    const dot = event.target.closest('[data-gallery-index]');
    if (dot) setDishGallerySlide(gallery, Number(dot.dataset.galleryIndex));
  });
  status.textContent = 'Finding more photos of this dish…';
  try {
    const params = new URLSearchParams({
      action: 'query',
      generator: 'search',
      gsrsearch: `filetype:bitmap "${recipe.title}"`,
      gsrnamespace: '6',
      gsrlimit: '8',
      prop: 'imageinfo',
      iiprop: 'url',
      iiurlwidth: '1200',
      format: 'json',
      origin: '*'
    });
    const response = await fetch(`https://commons.wikimedia.org/w/api.php?${params}`);
    if (!response.ok) throw new Error(`Wikimedia Commons returned HTTP ${response.status}`);
    const result = await response.json();
    if (token !== imageGalleryToken || !detailModal.contains(detail)) return;
    const pages = Object.values(result.query?.pages || {});
    const titleWords = recipe.title.toLowerCase().split(/\W+/).filter(word => word.length > 3);
    for (const page of pages) {
      const info = page.imageinfo?.[0];
      const pageTitle = String(page.title || '').replace(/^File:/i, '').replace(/[_-]/g, ' ').toLowerCase();
      const matchingWords = titleWords.filter(word => pageTitle.includes(word));
      if (!info?.thumburl || (titleWords.length && matchingWords.length === 0)) continue;
      if (gallery.images.some(image => image.url === info.thumburl || image.url === info.url)) continue;
      gallery.images.push({
        url: info.thumburl,
        source: `https://commons.wikimedia.org/wiki/${encodeURIComponent(page.title.replace(/ /g, '_'))}`,
        label: page.title.replace(/^File:/i, '').replace(/\.[^.]+$/, '').replace(/[_-]/g, ' ')
      });
    }
    if (!gallery.images.length) {
      status.textContent = 'No verified photos are available for this dish yet.';
      frame.classList.add('hidden');
      return;
    }
    frame.classList.remove('hidden');
    setDishGallerySlide(gallery, 0);
    status.textContent = gallery.images.length > 1
      ? `${gallery.images.length} photos · use the arrows or dots to browse`
      : 'Only one verified photo is available for this dish right now.';
  } catch (error) {
    if (token !== imageGalleryToken) return;
    console.error('Unable to load additional Wikimedia Commons dish photos.', error);
    status.textContent = `Could not load additional photos: ${error.message}`;
  }
}

function recipeDescription(value) {
  if (currentLanguage !== 'hi') return String(value ?? '');
  let match = String(value ?? '').match(/^(.+?) filled with (.+?)[.!?]?$/i);
  if (match) return `${foodText(match[1])} mein ${foodText(match[2])} bhara hota hai.`;
  match = String(value ?? '').match(/^(.+?) served with (.+?)[.!?]?$/i);
  if (match) return `${foodText(match[1])} ko ${foodText(match[2])} ke saath parosein.`;
  return foodText(value);
}

function savedRecipes() {
  try {
    const parsed = JSON.parse(localStorage.getItem(savedKey) || '[]');
    return Array.isArray(parsed) ? parsed.filter(Number.isSafeInteger) : [];
  } catch (error) {
    console.error('Unable to read saved recipes from this browser.', error);
    return [];
  }
}

function toast(message) {
  const element = document.querySelector('#toast');
  element.textContent = message;
  element.classList.add('show');
  clearTimeout(toast.timer);
  toast.timer = setTimeout(() => element.classList.remove('show'), 3500);
}

async function api(path, options = {}) {
  const response = await fetch(`api/${path}`, {
    credentials: 'same-origin',
    ...options,
    headers: { ...(options.body ? { 'Content-Type': 'application/json' } : {}), ...options.headers }
  });
  if (response.status === 204) return null;
  const responseText = await response.text();
  let payload = null;
  try {
    payload = responseText ? JSON.parse(responseText) : null;
  } catch {
    payload = null;
  }
  if (!response.ok) {
    const message = payload?.error || (response.status === 401
      ? 'Please sign in to continue.'
      : response.status === 403
        ? 'Sign in with an admin account to continue.'
        : response.status === 409
          ? 'An account with that email already exists.'
          : response.status === 422
            ? 'Check the required fields and try again.'
            : `Request failed (${response.status}).`);
    const error = new Error(message);
    error.status = response.status;
    throw error;
  }
  return payload;
}

function setAuthMode(mode) {
  authMode = mode;
  const registering = mode === 'register';
  const name = document.querySelector('#signup-name-wrap');
  const nameInput = name.querySelector('input');
  name.classList.toggle('hidden', !registering);
  nameInput.required = registering;
  document.querySelector('#auth-submit').innerHTML = registering
    ? `${t('createAccountButton')} <span>→</span>`
    : `${t('signIn')} <span>→</span>`;
  document.querySelector('#account-mode-toggle').textContent = registering
    ? t('alreadyAccount')
    : t('createAccount');
  document.querySelector('#account-title').textContent = registering
    ? t('registrationTitle')
    : t('accountTitle');
  document.querySelector('#account-message').textContent = registering
    ? t('registrationMessage')
    : t('accountMessage');
  document.querySelector('#account-hint').textContent = registering
    ? t('registrationHint')
    : t('demoHint');
  document.querySelector('#login-form [name="password"]').autocomplete = registering
    ? 'new-password'
    : 'current-password';
}

function openAccount() {
  const title = document.querySelector('#account-title');
  const message = document.querySelector('#account-message');
  const loginForm = document.querySelector('#login-form');
  const logout = document.querySelector('#logout');
  const hint = document.querySelector('#account-hint');
  const profileForm = document.querySelector('#profile-form');
  if (user) {
    title.textContent = `Hello, ${user.name}.`;
    message.textContent = `${user.email} · ${user.role.toLowerCase()}`;
    loginForm.classList.add('hidden');
    profileForm.classList.remove('hidden');
    profileForm.elements.name.value = user.name;
    profileForm.elements.email.value = user.email;
    profileForm.elements.password.value = '';
    logout.classList.remove('hidden');
    hint.classList.add('hidden');
    document.querySelector('#account-mode-toggle').classList.add('hidden');
    document.querySelector('#signup-name-wrap').classList.add('hidden');
  } else {
    title.textContent = t('accountTitle');
    message.textContent = t('accountMessage');
    loginForm.classList.remove('hidden');
    profileForm.classList.add('hidden');
    logout.classList.add('hidden');
    hint.classList.remove('hidden');
    document.querySelector('#account-mode-toggle').classList.remove('hidden');
    setAuthMode('login');
  }
  accountModal.classList.remove('hidden');
}

function updateAccount() {
  const initials = user?.name.split(/\s+/).map(part => part[0]).slice(0, 2).join('').toUpperCase() || '?';
  document.querySelectorAll('.account-open.avatar').forEach(button => { button.textContent = initials; });
  document.querySelector('.account-summary').innerHTML = user
    ? `<strong>${escapeHtml(user.name)}</strong><small>${escapeHtml(user.role.toLowerCase())}</small>`
    : `<strong>${escapeHtml(t('signIn'))}</strong><small>${escapeHtml(currentLanguage === 'hi' ? 'समुदाय से जुड़ें' : 'Join the community')}</small>`;
}

async function loadAccount() {
  try {
    const data = await api('auth');
    user = data.user || null;
    if (user?.role === 'ADMIN') {
      window.location.replace('admin.html');
      return;
    }
  } catch (error) {
    console.error('Unable to check the signed-in account.', error);
    toast('Could not check your sign-in status. Try again.');
  }
  updateAccount();
}

function visibleRecipes() {
  let result = recipes;
  if (view === 'saved') {
    const saved = new Set(savedRecipes());
    result = result.filter(recipe => saved.has(recipe.id));
  }
  if (category !== 'all') result = result.filter(recipe => recipe.category === category);
  if (region !== 'all') result = result.filter(recipe => recipe.region === region);
  if (diet !== 'all') result = result.filter(recipe =>
    String(recipe.dietaryTags || '').split(',').some(tag => tag.trim().toLowerCase() === diet.toLowerCase()));
  const privateListQuery = view === 'mine' ? myRecipesQuery : view === 'saved' ? query : '';
  if (privateListQuery) {
    const needle = privateListQuery.toLowerCase();
    result = result.filter(recipe => `${recipe.title} ${recipe.description} ${recipe.category}`.toLowerCase().includes(needle));
  }
  return result;
}

function renderMyRecipesTable() {
  const table = document.querySelector('#my-recipes-table');
  const empty = document.querySelector('#my-recipes-empty');
  if (!table || !empty) return;
  const items = visibleRecipes();
  document.querySelector('#my-recipes-count').textContent = `${items.length} ${items.length === 1 ? 'recipe' : 'recipes'}`;
  empty.classList.toggle('hidden', items.length > 0);
  if (!items.length) {
    empty.textContent = myRecipesQuery
      ? 'No recipes match your search. Try another title or category.'
      : "You haven't shared a recipe yet. Start with a favourite from your kitchen.";
  }
  table.innerHTML = items.map(recipe => {
    const totalMinutes = Number(recipe.prepMinutes || 0) + Number(recipe.cookMinutes || 0);
    const rating = Number(recipe.rating);
    return `<tr>
      <td><strong>${escapeHtml(recipe.title)}</strong><small>${escapeHtml(recipe.region || '')}</small></td>
      <td>${escapeHtml(languageText[currentLanguage].categories[recipe.category] || recipe.category)}</td>
      <td>${totalMinutes} min</td>
      <td><span class="status-pill recipe-status-${escapeHtml(String(recipe.status || 'PENDING').toLowerCase())}">${escapeHtml(recipe.status || 'PENDING')}</span></td>
      <td>${rating ? `${rating.toFixed(1)} ★ · ${Number(recipe.reviewCount) || 0}` : '—'}</td>
      <td class="my-recipes-actions">
        <button class="filter" type="button" data-edit-recipe="${recipe.id}">Edit</button>
        <button class="filter" type="button" data-delete-recipe="${recipe.id}">Delete</button>
      </td>
    </tr>`;
  }).join('');
}

function render() {
  const saved = new Set(savedRecipes());
  const items = visibleRecipes();
  grid.innerHTML = items.map(recipe => {
    const image = /^https?:\/\//i.test(recipe.imageUrl || '') ? escapeHtml(recipe.imageUrl) : '';
    const imageSource = /^https:\/\/commons\.wikimedia\.org\//i.test(recipe.imageSource || '')
      ? escapeHtml(recipe.imageSource)
      : '';
    const rating = Number(recipe.rating);
    const totalMinutes = Number(recipe.prepMinutes || 0) + Number(recipe.cookMinutes || 0);
    const tags = String(recipe.dietaryTags || '').split(',').map(tag => tag.trim()).filter(Boolean);
    return `<article class="recipe">
      <div class="recipe-img">${image
        ? `<img src="${image}" alt="${escapeHtml(recipe.title)}" loading="lazy">`
        : `<span class="photo-placeholder" role="img" aria-label="${escapeHtml(t('photoUnavailable'))}">${escapeHtml(t('photoUnavailable'))}</span>`}
        <button class="save${saved.has(recipe.id) ? ' is-saved' : ''}" type="button" data-save="${recipe.id}" aria-label="${saved.has(recipe.id) ? 'Remove saved recipe' : 'Save recipe'}">${saved.has(recipe.id) ? '♥' : '♡'}</button>
      </div>
      <div class="recipe-body">
        <span class="eyebrow recipe-category">${escapeHtml(languageText[currentLanguage].categories[recipe.category] || recipe.category)}${view === 'mine' ? ` · <span class="status-pill">${escapeHtml(recipe.status)}</span>` : ''}</span>
        <h3>${escapeHtml(recipe.title)}</h3>
        <p>${escapeHtml(recipeDescription(recipe.description))}</p>
        <div class="recipe-meta"><span class="rating">★ ${rating ? rating.toFixed(1) : 'New'}</span><span>${totalMinutes} ${currentLanguage === 'hi' ? 'मिनट' : 'min'}</span><span>${escapeHtml(currentLanguage === 'hi' ? ({ Easy: 'आसान', Intermediate: 'मध्यम', Advanced: 'थोड़ी मुश्किल' })[recipe.difficulty] || recipe.difficulty : recipe.difficulty)}</span></div>
        <div class="recipe-origin">${escapeHtml(currentLanguage === 'hi' ? regionsHi[recipe.region] || recipe.region : recipe.region)}${tags.length ? ` · ${tags.map(tag => escapeHtml(currentLanguage === 'hi' ? dietaryLabelsHi[tag] || tag : tag)).join(' · ')}` : ''}</div>
        ${imageSource ? `<a class="image-credit" href="${imageSource}" target="_blank" rel="noopener noreferrer">${escapeHtml(t('photoCredit'))}</a>` : ''}
        <button class="recipe-open" type="button" data-recipe="${recipe.id}">${escapeHtml(t('viewRecipe'))}</button>
        </div>
    </article>`;
  }).join('') || `<p class="muted empty-state">${view === 'saved' ? t('savedEmpty') : t('noResults')}</p>`;
  grid.querySelectorAll('.recipe-img img').forEach(image => image.addEventListener('error', () => {
    const placeholder = document.createElement('span');
    placeholder.className = 'photo-placeholder';
    placeholder.setAttribute('role', 'img');
    placeholder.setAttribute('aria-label', t('photoUnavailable'));
    placeholder.textContent = t('photoUnavailable');
    image.replaceWith(placeholder);
  }, { once: true }));
  renderMyRecipesTable();
  renderCommunity();
  const missingRecipePanel = document.querySelector('#missing-recipe-panel');
  const canSuggestRecipe = view === 'discover' && query.trim() && recipes.length === 0;
  missingRecipePanel.classList.toggle('hidden', !canSuggestRecipe);
  if (canSuggestRecipe) {
    document.querySelector('#missing-recipe-query').textContent = `“${query.trim()}”`;
  }
  document.querySelector('#hero-recipe-count').textContent = String(recipes.length);
  document.querySelectorAll('[data-count-for]').forEach(counter => {
    const key = counter.dataset.countFor;
    const count = key === 'all' ? recipes.length : recipes.filter(recipe => recipe.category === key).length;
    counter.textContent = String(count);
    counter.classList.toggle('hidden', count === 0 && query !== '');
  });
}

function addRecipeRegions() {
  const select = document.querySelector('#region-filter');
  const selectedRegion = select.value;
  const existing = new Set([...select.options].map(option => option.value));
  for (const regionName of new Set(recipes.map(recipe => recipe.region).filter(Boolean))) {
    if (existing.has(regionName)) continue;
    const option = document.createElement('option');
    option.value = regionName;
    option.dataset.english = regionName;
    option.textContent = currentLanguage === 'hi' ? regionsHi[regionName] || regionName : regionName;
    select.append(option);
  }
  select.value = selectedRegion;
}

function updateViewTitle() {
  const titles = {
    discover: [t('discover'), t('allRecipes'), t('fresh'), t('findFavourite')],
    saved: [t('saved'), currentLanguage === 'hi' ? 'आपका संग्रह' : 'Your collection',
      currentLanguage === 'hi' ? 'आपका संग्रह' : 'YOUR COLLECTION',
      currentLanguage === 'hi' ? 'आपके सहेजे व्यंजन' : 'Recipes you saved'],
    mine: [t('myRecipes'), currentLanguage === 'hi' ? 'आपकी पोस्ट' : 'Your submissions',
      currentLanguage === 'hi' ? 'आपकी रसोई' : 'YOUR KITCHEN',
      currentLanguage === 'hi' ? 'आपके साझा किए व्यंजन' : 'Recipes you shared'],
    community: [t('community'), currentLanguage === 'hi' ? 'आपकी मेज' : 'The community table',
      t('communityLatest'), t('communityLatestTitle')],
    reviews: [currentLanguage === 'hi' ? 'मेरी समीक्षाएँ' : 'My reviews',
      currentLanguage === 'hi' ? 'आपकी राय' : 'Your ratings and comments',
      currentLanguage === 'hi' ? 'आपका योगदान' : 'YOUR CONTRIBUTIONS',
      currentLanguage === 'hi' ? 'आपकी समीक्षाएँ' : 'Ratings and comments']
  };
  const [breadcrumb, label, eyebrow, heading] = titles[view];
  document.querySelector('#breadcrumb').textContent = breadcrumb;
  document.querySelector('#view-label').textContent = label;
  document.querySelector('#section-eyebrow').textContent = eyebrow;
  document.querySelector('#section-title').textContent = heading;
}

async function loadRecipes() {
  const loadToken = ++recipeLoadToken;
  const params = new URLSearchParams();
  if (view === 'mine') {
    params.set('mine', 'true');
  } else {
    if (query && (view === 'discover' || view === 'community')) params.set('q', query);
  }
  grid.innerHTML = `<p class="muted">${escapeHtml(t('loading'))}</p>`;
  document.querySelector('#missing-recipe-panel').classList.add('hidden');
  try {
    const loadedRecipes = await api(`recipes${params.size ? `?${params}` : ''}`);
    if (loadToken !== recipeLoadToken) return;
    recipes = loadedRecipes;
    addRecipeRegions();
    render();
  } catch (error) {
    if (loadToken !== recipeLoadToken) return;
    console.error('Unable to load recipes.', error);
    grid.innerHTML = `<p class="muted empty-state">${escapeHtml(t('loadError'))} ${escapeHtml(error.message)} <button class="filter" type="button" id="retry-recipes">${escapeHtml(t('tryAgain'))}</button></p>`;
  }
}

async function loadUserReviews() {
  const list = document.querySelector('#user-review-list');
  list.innerHTML = '<p class="muted">Loading your reviews…</p>';
  try {
    const reviews = await api('reviews?mine=true');
    userReviews = reviews;
    list.innerHTML = reviews.map(review => `<article class="user-review-card">
      <div><strong>${escapeHtml(review.recipeTitle)}</strong><span class="rating">${'★'.repeat(review.rating)}${'☆'.repeat(5 - review.rating)}</span></div>
      <p>${escapeHtml(review.comment)}</p><time>${escapeHtml(new Date(review.createdAt).toLocaleString())}</time>
      <button class="filter" type="button" data-edit-review="${review.id}">Edit</button>
      <button class="filter" type="button" data-delete-review="${review.id}">Delete review</button>
    </article>`).join('') || '<p class="muted">You have not reviewed a recipe yet.</p>';
  } catch (error) {
    console.error('Unable to load your reviews.', error);
    list.innerHTML = `<p class="muted">Could not load your reviews: ${escapeHtml(error.message)}</p>`;
  }
}

async function setView(nextView) {
  if (['mine', 'reviews'].includes(nextView) && !user) {
    toast('Sign in to open your dashboard.');
    openAccount();
    return;
  }
  view = nextView;
  const communityView = view === 'community';
  const reviewsView = view === 'reviews';
  const mineView = view === 'mine';
  document.querySelector('#discover').classList.toggle('hidden', communityView || reviewsView || mineView);
  document.querySelector('#community-hub').classList.toggle('hidden', !communityView);
  document.querySelector('#my-recipes-dashboard').classList.toggle('hidden', !mineView);
  document.querySelector('#home-inspiration').classList.toggle('hidden', communityView || reviewsView || mineView);
  document.querySelector('#missing-recipe-panel').classList.add('hidden');
  document.querySelector('#user-reviews').classList.toggle('hidden', !reviewsView);
  document.querySelector('.section-head').classList.toggle('hidden', reviewsView || mineView);
  grid.classList.toggle('hidden', reviewsView || mineView);
  document.querySelector('.sidebar').classList.remove('open');
  category = 'all';
  region = 'all';
  diet = 'all';
  query = '';
  document.querySelector('#search').value = '';
  document.querySelector('#region-filter').value = 'all';
  document.querySelector('#diet-filter').value = 'all';
  document.querySelectorAll('nav [data-view]').forEach(link => link.classList.toggle('active', link.dataset.view === view));
  document.querySelectorAll('[data-category]').forEach(button => button.classList.toggle('active', button.dataset.category === 'all'));
  updateViewTitle();
  if (mineView) {
    myRecipesQuery = '';
    document.querySelector('#my-recipes-search').value = '';
  }
  if (reviewsView) await loadUserReviews();
  else await loadRecipes();
  const target = reviewsView ? '#user-reviews' : mineView ? '#my-recipes-dashboard' : communityView ? '#community-hub' : '#recipe-grid';
  document.querySelector(target).scrollIntoView({ behavior: 'smooth', block: 'start' });
}

async function toggleSaved(id) {
  const saved = new Set(savedRecipes());
  if (saved.has(id)) {
    saved.delete(id);
    toast('Removed from your saved recipes.');
  } else {
    saved.add(id);
    toast('Recipe saved to your collection.');
  }
  localStorage.setItem(savedKey, JSON.stringify([...saved]));
  render();
}

async function openRecipe(id) {
  const recipe = recipes.find(item => item.id === id);
  if (!recipe) {
    toast(t('invalidRecipe'));
    return;
  }
  imageGalleryToken++;
  selectedRecipeId = id;
  const ingredients = String(recipe.ingredients || '').split(/\r?\n/).filter(Boolean);
  const instructions = buildDetailedInstructions(recipe);
  const tags = String(recipe.dietaryTags || '').split(',').map(tag => tag.trim()).filter(Boolean);
  const image = /^https?:\/\//i.test(recipe.imageUrl || '') ? escapeHtml(recipe.imageUrl) : '';
  const imageSource = /^https:\/\/commons\.wikimedia\.org\//i.test(recipe.imageSource || '')
    ? escapeHtml(recipe.imageSource)
    : '';
  const detail = document.querySelector('#detail-content');
  detail.innerHTML = `<button class="close" type="button" data-close aria-label="${escapeHtml(currentLanguage === 'hi' ? 'बंद करें' : 'Close')}">×</button>
    <p class="eyebrow coral">${escapeHtml(languageText[currentLanguage].categories[recipe.category] || recipe.category)} · ${escapeHtml(currentLanguage === 'hi' ? regionsHi[recipe.region] || recipe.region : recipe.region)} · ${escapeHtml(currentLanguage === 'hi' ? ({ Easy: 'आसान', Intermediate: 'मध्यम', Advanced: 'थोड़ी मुश्किल' })[recipe.difficulty] || recipe.difficulty : recipe.difficulty)}</p>
    <h2 id="detail-title">${escapeHtml(recipe.title)}</h2>
    <p class="muted">${escapeHtml(recipeDescription(recipe.description))}</p>
    <div class="dish-gallery-frame${image ? '' : ' hidden'}">
      <img class="dish-gallery-image" src="${image}" alt="${escapeHtml(recipe.title)}" loading="lazy">
      <button class="dish-gallery-arrow previous hidden" type="button" data-gallery-direction="previous" aria-label="Previous photo">‹</button>
      <button class="dish-gallery-arrow next hidden" type="button" data-gallery-direction="next" aria-label="Next photo">›</button>
      <span class="dish-gallery-count">1 / 1</span>
      <p class="dish-gallery-caption">${escapeHtml(recipe.title)}</p>
    </div>
    <div class="dish-gallery-dots" aria-label="Dish photos"></div>
    <a class="dish-gallery-credit" href="${imageSource || image}" target="_blank" rel="noopener noreferrer">${image ? 'Photo source' : ''}</a>
    <p class="dish-gallery-status muted" role="status" aria-live="polite">Finding more photos of this dish…</p>
    <p class="recipe-author">${escapeHtml(currentLanguage === 'hi' ? 'साझा किया' : 'Shared by')} ${escapeHtml(recipe.authorName || (currentLanguage === 'hi' ? 'घरेलू रसोइया' : 'a home cook'))} · ${Number(recipe.prepMinutes || 0) + Number(recipe.cookMinutes || 0)} ${escapeHtml(currentLanguage === 'hi' ? 'मिनट' : 'min')}</p>
    ${imageSource ? `<p><a class="image-credit" href="${imageSource}" target="_blank" rel="noopener noreferrer">${escapeHtml(t('photoCredit'))}</a></p>` : ''}
    ${tags.length ? `<p class="recipe-origin">${tags.map(tag => escapeHtml(currentLanguage === 'hi' ? dietaryLabelsHi[tag] || tag : tag)).join(' · ')}</p>` : ''}
    <p class="recipe-origin">★ ${Number(recipe.rating) ? Number(recipe.rating).toFixed(1) : (currentLanguage === 'hi' ? 'नई' : 'New')} · ${Number(recipe.reviewCount) || 0} ${escapeHtml(t('reviews'))}</p>
    <h3>${escapeHtml(t('ingredients'))}</h3>${currentLanguage === 'hi' ? `<p class="muted translation-note">${escapeHtml(t('translationNote'))}</p>` : ''}<ul class="detail-list">${ingredients.map(item => `<li>${escapeHtml(currentLanguage === 'hi' ? foodText(item) : item)}</li>`).join('') || '<li>सामग्री सूचीबद्ध नहीं है।</li>'}</ul>
    <h3>${escapeHtml(t('instructions'))}</h3><ol class="detail-list">${instructions.map(item => `<li>${escapeHtml(item)}</li>`).join('') || `<li>${escapeHtml(t('stepsUnavailable'))}</li>`}</ol>
    <h3>${escapeHtml(t('reviews'))}</h3><div id="reviews-list"><p class="muted">${escapeHtml(t('loadingReviews'))}</p></div>
    <form id="review-form">
      <label>${escapeHtml(t('rating'))}<select name="rating" required><option value="">${escapeHtml(t('chooseRating'))}</option><option value="5">5 — ${currentLanguage === 'hi' ? 'बहुत पसंद आया' : 'Loved it'}</option><option value="4">4 — ${currentLanguage === 'hi' ? 'बहुत अच्छा' : 'Really good'}</option><option value="3">3 — ${currentLanguage === 'hi' ? 'अच्छा' : 'Good'}</option><option value="2">2 — ${currentLanguage === 'hi' ? 'और बेहतर हो सकता है' : 'Could be better'}</option><option value="1">1 — ${currentLanguage === 'hi' ? 'पसंद नहीं आया' : 'Not for me'}</option></select></label>
      <label>${escapeHtml(t('review'))}<textarea name="comment" required maxlength="500" placeholder="${escapeHtml(t('reviewPlaceholder'))}"></textarea></label>
      <button class="button coral-btn" type="submit">${escapeHtml(t('postReview'))} <span>→</span></button>
    </form>`;
  detailModal.classList.remove('hidden');
  loadDishGallery(recipe, detail);
  try {
    const reviews = await api(`reviews/${id}`);
    document.querySelector('#reviews-list').innerHTML = reviews.map(review =>
      `<article class="review"><strong>${escapeHtml(review.userName)}</strong><span class="rating"> ★ ${review.rating}/5</span><p>${escapeHtml(review.comment)}</p></article>`
    ).join('') || `<p class="muted">${escapeHtml(t('noReviews'))}</p>`;
  } catch (error) {
    console.error('Unable to load recipe reviews.', error);
    document.querySelector('#reviews-list').textContent = `Could not load reviews: ${error.message}`;
  }
}

document.querySelectorAll('[data-view]').forEach(link => link.addEventListener('click', event => {
  event.preventDefault();
  setView(link.dataset.view);
}));

document.querySelector('#home-guide-discover').addEventListener('click', () => setView('discover'));
document.querySelector('#home-guide-saved').addEventListener('click', () => setView('saved'));
document.querySelectorAll('.account-open').forEach(button => button.addEventListener('click', openAccount));
document.querySelector('#notifications').addEventListener('click', () => toast('You are all caught up.'));
document.querySelector('#language-select').addEventListener('change', event => applyLanguage(event.target.value));
document.querySelector('#surprise-recipe').addEventListener('click', () => {
  const candidates = visibleRecipes();
  if (!candidates.length) {
    toast(t('surpriseEmpty'));
    return;
  }
  const recipe = candidates[Math.floor(Math.random() * candidates.length)];
  openRecipe(recipe.id);
});
document.querySelector('#account-mode-toggle').addEventListener('click', () => {
  setAuthMode(authMode === 'login' ? 'register' : 'login');
});
document.querySelector('.mobile-menu').addEventListener('click', () => document.querySelector('.sidebar').classList.toggle('open'));
document.querySelectorAll('[data-open="share"]').forEach(button => button.addEventListener('click', () => {
  openRecipeSubmission();
}));
document.querySelectorAll('[data-close]').forEach(button => button.addEventListener('click', () => button.closest('.modal').classList.add('hidden')));
document.addEventListener('click', event => {
  const close = event.target.closest('[data-close]');
  if (close) {
    const closingModal = close.closest('.modal');
    closingModal.classList.add('hidden');
    if (closingModal === accountModal) pendingRecipeTitle = null;
    if (closingModal === detailModal) imageGalleryToken++;
  }
});
document.querySelectorAll('.modal').forEach(element => element.addEventListener('click', event => {
  if (event.target === element) {
    element.classList.add('hidden');
    if (element === accountModal) pendingRecipeTitle = null;
    if (element === detailModal) imageGalleryToken++;
  }
}));
document.addEventListener('keydown', event => {
  if (event.key === 'Escape') {
    if (!accountModal.classList.contains('hidden')) pendingRecipeTitle = null;
    document.querySelectorAll('.modal').forEach(element => element.classList.add('hidden'));
    imageGalleryToken++;
  }
  if (event.key === '/' && !['INPUT', 'TEXTAREA'].includes(document.activeElement.tagName)) {
    event.preventDefault();
    document.querySelector('#search').focus();
  }
});

document.querySelectorAll('[data-category]').forEach(button => button.addEventListener('click', async () => {
  category = button.dataset.category;
  document.querySelectorAll('[data-category]').forEach(filter => filter.classList.toggle('active', filter === button));
  render();
}));
document.querySelector('#region-filter').addEventListener('change', event => {
  region = event.target.value;
  render();
});
document.querySelector('#diet-filter').addEventListener('change', event => {
  diet = event.target.value;
  render();
});

document.querySelector('#search').addEventListener('input', event => {
  query = event.target.value.trim();
  clearTimeout(searchTimer);
  searchTimer = setTimeout(() => {
    if (view === 'mine' && !user) return;
    if (view === 'discover') loadRecipes();
    else render();
  }, 250);
});

document.querySelector('#my-recipes-search').addEventListener('input', event => {
  myRecipesQuery = event.currentTarget.value.trim();
  renderMyRecipesTable();
});

function openRecipeEditor(recipeId) {
  const recipe = recipes.find(item => item.id === recipeId);
  if (!recipe) return;
  const form = document.querySelector('#recipe-form');
  form.dataset.recipeId = String(recipe.id);
  for (const field of ['title', 'category', 'difficulty', 'region', 'prepMinutes', 'cookMinutes', 'imageUrl', 'description', 'ingredients', 'instructions']) {
    if (form.elements[field]) form.elements[field].value = recipe[field] ?? '';
  }
  form.querySelectorAll('[name="dietaryTags"]').forEach(input => { input.checked = false; });
  new Set(String(recipe.dietaryTags || '').split(',').map(tag => tag.trim()).filter(Boolean)).forEach(tag => {
    const checkbox = [...form.querySelectorAll('[name="dietaryTags"]')].find(input => input.value === tag);
    if (checkbox) checkbox.checked = true;
  });
  document.querySelector('#share-title').textContent = 'Edit your recipe';
  document.querySelector('#recipe-form [type="submit"]').firstChild.textContent = 'Update and resubmit ';
  modal.classList.remove('hidden');
}

async function deleteUserRecipe(recipeId, button) {
  if (!window.confirm('Delete this recipe and its reviews? This cannot be undone.')) return;
  if (button) button.disabled = true;
  try {
    await api(`recipes/${recipeId}`, { method: 'DELETE' });
    toast('Recipe deleted.');
    await loadRecipes();
  } catch (error) {
    if (button) button.disabled = false;
    toast(`Could not delete recipe: ${error.message}`);
  }
}

grid.addEventListener('click', event => {
  const edit = event.target.closest('[data-edit-recipe]');
  if (edit) {
    openRecipeEditor(Number(edit.dataset.editRecipe));
    return;
  }
  const remove = event.target.closest('[data-delete-recipe]');
  if (remove) {
    deleteUserRecipe(Number(remove.dataset.deleteRecipe), remove);
    return;
  }
  const save = event.target.closest('[data-save]');
  if (save) {
    toggleSaved(Number(save.dataset.save));
    return;
  }
  const recipe = event.target.closest('[data-recipe]');
  if (recipe) openRecipe(Number(recipe.dataset.recipe));
  if (event.target.id === 'retry-recipes') loadRecipes();
});

document.querySelector('#my-recipes-table').addEventListener('click', event => {
  const edit = event.target.closest('[data-edit-recipe]');
  if (edit) {
    openRecipeEditor(Number(edit.dataset.editRecipe));
    return;
  }
  const remove = event.target.closest('[data-delete-recipe]');
  if (remove) deleteUserRecipe(Number(remove.dataset.deleteRecipe), remove);
});

document.querySelector('#login-form').addEventListener('submit', async event => {
  event.preventDefault();
  const form = event.currentTarget;
  const submit = form.querySelector('[type="submit"]');
  const authError = document.querySelector('#auth-error');
  authError.classList.add('hidden');
  authError.textContent = '';
  submit.disabled = true;
  try {
    const credentials = Object.fromEntries(new FormData(form));
    const result = await api('auth', {
      method: 'POST',
      body: JSON.stringify({ ...credentials, action: authMode, portal: 'user' })
    });
    user = result.user;
    updateAccount();
    accountModal.classList.add('hidden');
    form.reset();
    setAuthMode('login');
    toast(result.message);
    if (pendingRecipeTitle !== null) {
      const recipeTitle = document.querySelector('#recipe-form [name="title"]');
      if (pendingRecipeTitle) recipeTitle.value = pendingRecipeTitle;
      pendingRecipeTitle = null;
      if (pendingRecipeDraft) {
        const recipeForm = document.querySelector('#recipe-form');
        for (const [name, value] of Object.entries(pendingRecipeDraft.values)) {
          if (recipeForm.elements[name]) recipeForm.elements[name].value = value;
        }
        recipeForm.querySelectorAll('[name="dietaryTags"]').forEach(input => {
          input.checked = pendingRecipeDraft.dietaryTags.includes(input.value);
        });
        pendingRecipeDraft = null;
      }
      modal.classList.remove('hidden');
    }
    if (view === 'mine') await loadRecipes();
  } catch (error) {
    authError.textContent = error.message;
    authError.classList.remove('hidden');
    toast(`${authMode === 'register' ? t('registrationFailed') : t('signInFailed')}: ${error.message}`);
  } finally {
    submit.disabled = false;
  }
});

document.querySelector('#logout').addEventListener('click', async () => {
  try {
    await api('auth', { method: 'DELETE' });
    user = null;
    updateAccount();
    accountModal.classList.add('hidden');
    if (view === 'mine') await setView('discover');
    toast('You have signed out.');
  } catch (error) {
    toast(`Could not sign out: ${error.message}`);
  }
});

document.querySelector('#recipe-form').addEventListener('submit', async event => {
  event.preventDefault();
  const form = event.currentTarget;
  const submit = form.querySelector('[type="submit"]');
  const data = Object.fromEntries(new FormData(form));
  data.prepMinutes = Number(data.prepMinutes);
  data.cookMinutes = Number(data.cookMinutes);
  const recipeId = form.dataset.recipeId;
  submit.disabled = true;
  try {
    const dietaryTags = new FormData(form).getAll('dietaryTags');
    const result = await api(recipeId ? `recipes/${recipeId}` : 'recipes', {
      method: recipeId ? 'PUT' : 'POST',
      body: JSON.stringify({
        ...data,
        dietaryTags: dietaryTags.join(',')
      })
    });
    form.reset();
    delete form.dataset.recipeId;
    modal.classList.add('hidden');
    document.querySelector('#share-title').textContent = t('shareTitle');
    document.querySelector('#recipe-form [type="submit"]').firstChild.textContent = `${t('submitForReview')} `;
    toast(result.message);
    await setView('mine');
  } catch (error) {
    if (error.status === 401) {
      pendingRecipeTitle = form.elements.title.value;
      pendingRecipeDraft = {
        values: data,
        dietaryTags: new FormData(form).getAll('dietaryTags')
      };
      modal.classList.add('hidden');
      openAccount();
      toast('Please sign in to continue submitting your recipe.');
    } else {
      toast(`Could not submit your recipe: ${error.message}`);
    }
  } finally {
    submit.disabled = false;
  }
});

document.querySelector('#profile-form').addEventListener('submit', async event => {
  event.preventDefault();
  const form = event.currentTarget;
  const submit = form.querySelector('[type="submit"]');
  submit.disabled = true;
  try {
    const result = await api('auth', {
      method: 'PATCH',
      body: JSON.stringify(Object.fromEntries(new FormData(form)))
    });
    user = result.user;
    updateAccount();
    form.elements.name.value = user.name;
    form.elements.email.value = user.email;
    form.elements.password.value = '';
    toast(result.message);
  } catch (error) {
    toast(`Could not update profile: ${error.message}`);
  } finally {
    submit.disabled = false;
  }
});

document.querySelector('#user-review-list').addEventListener('click', async event => {
  const editButton = event.target.closest('[data-edit-review]');
  if (editButton) {
    const review = userReviews.find(item => item.id === Number(editButton.dataset.editReview));
    if (!review) return;
    await openRecipe(review.recipeId);
    const form = document.querySelector('#review-form');
    if (form) {
      form.elements.rating.value = String(review.rating);
      form.elements.comment.value = review.comment;
      form.scrollIntoView({ behavior: 'smooth', block: 'center' });
    }
    return;
  }
  const button = event.target.closest('[data-delete-review]');
  if (!button) return;
  if (!window.confirm('Delete this review?')) return;
  button.disabled = true;
  try {
    await api(`reviews/${button.dataset.deleteReview}`, { method: 'DELETE' });
    toast('Review deleted.');
    await loadUserReviews();
  } catch (error) {
    button.disabled = false;
    toast(`Could not delete review: ${error.message}`);
  }
});

document.querySelector('#detail-content').addEventListener('submit', async event => {
  if (event.target.id !== 'review-form') return;
  event.preventDefault();
  if (!user) {
    openAccount();
    toast('Sign in to leave a review.');
    return;
  }
  const form = event.target;
  const submit = form.querySelector('[type="submit"]');
  submit.disabled = true;
  try {
    const result = await api(`reviews/${selectedRecipeId}`, {
      method: 'POST',
      body: JSON.stringify(Object.fromEntries(new FormData(form)))
    });
    toast(result.message);
    await openRecipe(selectedRecipeId);
    await loadRecipes();
    if (view === 'reviews') await loadUserReviews();
  } catch (error) {
    toast(`Could not post your review: ${error.message}`);
  } finally {
    submit.disabled = false;
  }
});

applyLanguage(currentLanguage);
loadAccount().then(loadRecipes).catch(error => {
  console.error('Unable to initialize RecipeHub.', error);
  toast('RecipeHub could not finish loading. Refresh the page and try again.');
});
