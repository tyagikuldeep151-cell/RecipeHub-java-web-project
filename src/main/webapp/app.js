const grid = document.querySelector('#recipe-grid');
const modal = document.querySelector('#share');
const accountModal = document.querySelector('#account');
const detailModal = document.querySelector('#recipe-detail');
const savedKey = 'recipehub.savedRecipes';
const api = window.recipeHubApi;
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
    : t('accountHint');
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
  document.querySelector('#recipe-results-summary').textContent =
    t('recipeResultsSummary').replace('{count}', String(items.length));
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
    const sharedRecipe = new URL(window.location.href).searchParams.get('recipe');
    if (sharedRecipe !== null) {
      const recipeId = Number(sharedRecipe);
      const cleanUrl = new URL(window.location.href);
      cleanUrl.searchParams.delete('recipe');
      window.history.replaceState(window.history.state, '', cleanUrl.href);
      if (!Number.isSafeInteger(recipeId) || recipeId <= 0 || !recipes.some(recipe => recipe.id === recipeId)) {
        toast(t('invalidRecipe'));
      } else {
        await openRecipe(recipeId);
      }
    }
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
  document.querySelector('#clear-search').hidden = true;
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

async function copyRecipeLink(id) {
  const link = new URL(window.location.href);
  link.search = '';
  link.hash = '';
  link.searchParams.set('recipe', String(id));
  try {
    if (!navigator.clipboard?.writeText) throw new Error('Clipboard access is unavailable.');
    await navigator.clipboard.writeText(link.href);
    toast(t('recipeLinkCopied'));
  } catch (error) {
    console.error('Unable to copy the recipe link.', error);
    toast(t('recipeLinkCopyFailed'));
  }
}

async function openRecipe(id) {
  const recipe = recipes.find(item => item.id === id);
  if (!recipe) {
    toast(t('invalidRecipe'));
    return;
  }
  invalidateDishGallery();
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
    ${recipe.status === 'APPROVED' ? `<button class="filter share-recipe-link" type="button" data-share-recipe="${recipe.id}">${escapeHtml(t('copyRecipeLink'))}</button>` : ''}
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
  const shareRecipeButton = event.target.closest('[data-share-recipe]');
  if (shareRecipeButton) copyRecipeLink(Number(shareRecipeButton.dataset.shareRecipe));
  const close = event.target.closest('[data-close]');
  if (close) {
    const closingModal = close.closest('.modal');
    closingModal.classList.add('hidden');
    if (closingModal === accountModal) pendingRecipeTitle = null;
    if (closingModal === detailModal) invalidateDishGallery();
  }
});
document.querySelectorAll('.modal').forEach(element => element.addEventListener('click', event => {
  if (event.target === element) {
    element.classList.add('hidden');
    if (element === accountModal) pendingRecipeTitle = null;
    if (element === detailModal) invalidateDishGallery();
  }
}));
document.addEventListener('keydown', event => {
  if (event.key === 'Escape') {
    if (!accountModal.classList.contains('hidden')) pendingRecipeTitle = null;
    document.querySelectorAll('.modal').forEach(element => element.classList.add('hidden'));
    invalidateDishGallery();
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
  document.querySelector('#clear-search').hidden = event.target.value.length === 0;
  clearTimeout(searchTimer);
  searchTimer = setTimeout(() => {
    if (view === 'mine' && !user) return;
    if (view === 'discover') loadRecipes();
    else render();
  }, 250);
});
document.querySelector('#clear-search').addEventListener('click', () => {
  const searchInput = document.querySelector('#search');
  searchInput.value = '';
  searchInput.focus();
  searchInput.dispatchEvent(new Event('input', { bubbles: true }));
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
