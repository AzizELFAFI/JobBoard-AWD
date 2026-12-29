const filters = document.querySelector('#filters');
const cards = document.querySelector('#jobs');
const status = document.querySelector('#status');
const category = filters.elements.category;
const categoryNames = new Map();
let currentRequest;

async function json(path, signal) {
  const token = window.jobBoardAccessToken;
  const response = await fetch(path, { signal, headers: token ? { Authorization: 'Bearer ' + token } : {} });
  if (response.status === 401) throw new Error('Connectez-vous pour consulter les offres.');
  if (!response.ok) throw new Error('Service des offres indisponible. Réessayez dans un instant.');
  return response.json();
}

function textElement(tag, content, cssClass) {
  const element = document.createElement(tag);
  element.textContent = content;
  if (cssClass) element.className = cssClass;
  return element;
}

async function loadJobs() {
  currentRequest?.abort();
  currentRequest = new AbortController();
  const { signal } = currentRequest;
  const query = new URLSearchParams({ available: 'true' });
  if (category.value) query.set('categoryId', category.value);
  status.textContent = 'Chargement des offres…';
  try {
    const jobs = await json('/api/jobs?' + query, signal);
    const keyword = filters.elements.search.value.trim().toLocaleLowerCase('fr');
    const matches = jobs.filter(job => [job.name, job.description].some(
      value => value?.toLocaleLowerCase('fr').includes(keyword)
    ));
    cards.replaceChildren(...matches.map(job => {
      const card = document.createElement('article');
      const categoryName = job.category?.name || categoryNames.get(job.categoryId) || 'Offre ouverte';
      card.append(textElement('span', categoryName), textElement('h3', job.name));
      if (job.description) card.append(textElement('p', job.description, 'job-description'));
      if (job.date) card.append(textElement('p', new Intl.DateTimeFormat('fr-TN').format(new Date(job.date + 'T12:00:00'))));
      return card;
    }));
    status.textContent = matches.length ? matches.length + (matches.length === 1 ? ' offre' : ' offres') : 'Aucune offre ne correspond à votre recherche.';
  } catch (error) {
    if (error.name === 'AbortError') return;
    cards.replaceChildren();
    status.textContent = error.message;
  }
}

async function refresh() {
  try {
    const categories = await json('/api/categories');
    for (const item of categories) categoryNames.set(item.id, item.name);
    category.replaceChildren(new Option('Toutes les catégories', ''), ...categories.map(item => new Option(item.name, item.id)));
  } catch { /* The results view displays the authentication or availability error. */ }
  await loadJobs();
}
filters.addEventListener('submit', event => { event.preventDefault(); void loadJobs(); });
category.addEventListener('change', () => void loadJobs());
window.addEventListener('jobboard-authenticated', () => void refresh());
void refresh();
