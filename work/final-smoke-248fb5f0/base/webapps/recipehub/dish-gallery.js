window.RecipeHubDishGallery = {
  setSlide(gallery, index) {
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
  },

  async load(recipe, detail, detailModal, tokenProvider) {
    const token = tokenProvider();
    const frame = detail.querySelector('.dish-gallery-frame');
    const status = detail.querySelector('.dish-gallery-status');
    if (!frame || !status) return;
    const gallery = { element: detail, title: recipe.title, index: 0, images: [] };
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
    this.setSlide(gallery, 0);
    detail.querySelector('[data-gallery-direction="previous"]')?.addEventListener('click',
      () => this.setSlide(gallery, gallery.index - 1));
    detail.querySelector('[data-gallery-direction="next"]')?.addEventListener('click',
      () => this.setSlide(gallery, gallery.index + 1));
    detail.querySelector('.dish-gallery-dots')?.addEventListener('click', event => {
      const dot = event.target.closest('[data-gallery-index]');
      if (dot) this.setSlide(gallery, Number(dot.dataset.galleryIndex));
    });
    status.textContent = 'Finding more photos of this dish…';
    try {
      const params = new URLSearchParams({
        action: 'query', generator: 'search',
        gsrsearch: `filetype:bitmap "${recipe.title}"`, gsrnamespace: '6',
        gsrlimit: '8', prop: 'imageinfo', iiprop: 'url', iiurlwidth: '1200',
        format: 'json', origin: '*'
      });
      const response = await fetch(`https://commons.wikimedia.org/w/api.php?${params}`);
      if (!response.ok) throw new Error(`Wikimedia Commons returned HTTP ${response.status}`);
      const result = await response.json();
      if (token !== window.RecipeHubDishGalleryToken || !detailModal.contains(detail)) return;
      const pages = Object.values(result.query?.pages || {});
      const titleWords = recipe.title.toLowerCase().split(/\W+/).filter(word => word.length > 3);
      for (const page of pages) {
        const info = page.imageinfo?.[0];
        const pageTitle = String(page.title || '').replace(/^File:/i, '').replace(/[_-]/g, ' ').toLowerCase();
        if (!info?.thumburl || (titleWords.length && !titleWords.some(word => pageTitle.includes(word)))) continue;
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
      this.setSlide(gallery, 0);
      status.textContent = gallery.images.length > 1
        ? `${gallery.images.length} photos · use the arrows or dots to browse`
        : 'Only one verified photo is available for this dish right now.';
    } catch (error) {
      if (token !== window.RecipeHubDishGalleryToken) return;
      console.error('Unable to load additional Wikimedia Commons dish photos.', error);
      status.textContent = `Could not load additional photos: ${error.message}`;
    }
  }
};
