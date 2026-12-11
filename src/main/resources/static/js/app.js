let cfg = { closeAt: null, tiers: [], pay: {} };
let contestants = [], activeId = null, selectedTier = 0, activeCat = "all";
let closeAt = null;

const grid = document.getElementById("grid");
const overlay = document.getElementById("overlay");
const tiersEl = document.getElementById("tiers");
const toastEl = document.getElementById("toast");

setInterval(function() {
  if (!closeAt) return;
  const diff = Math.max(0, closeAt - Date.now());
  const pad = function(n) { return String(n).padStart(2, "0"); };
  document.getElementById("cdDays").textContent = pad(Math.floor(diff / 86400000));
  document.getElementById("cdHours").textContent = pad(Math.floor((diff % 86400000) / 3600000));
  document.getElementById("cdMins").textContent = pad(Math.floor((diff % 3600000) / 60000));
  document.getElementById("cdSecs").textContent = pad(Math.floor((diff % 60000) / 1000));
}, 1000);

async function boot() {
  cfg = await fetch("/api/public/config").then(function(r) { return r.json(); });
  closeAt = new Date(cfg.closeAt).getTime();
  document.getElementById("payNumber").textContent = cfg.pay.number;
  document.getElementById("payName").textContent = cfg.pay.name;
  renderTiers();
  await load();
}

async function load() {
  contestants = await fetch("/api/public/contestants").then(function(r) { return r.json(); });
  renderGrid(); 
  renderSpotlight();
}

function renderTiers() {
  tiersEl.innerHTML = cfg.tiers.map(function(t, i) {
    var selClass = i === 0 ? 'sel' : '';
    var voteText = t.votes === 1 ? 'vote' : 'votes';
    return '<button class="tier ' + selClass + '" data-i="' + i + '">' +
      '<span class="tier-votes">' + t.votes + ' ' + voteText + '</span>' +
      '<span class="tier-amount">KES ' + t.amount + '</span>' +
    '</button>';
  }).join("");
}

function renderSpotlight() {
  const body = document.getElementById("spotlightBody");
  const named = contestants.filter(function(c) { return c.name && c.name.trim(); });
  const top = named.sort(function(a, b) { return b.votes - a.votes; })[0];
  
  if (!top || top.votes === 0) { 
    body.innerHTML = '<div class="spotlight-empty">No votes yet — be the first to crown someone.</div>'; 
    return; 
  }
  
  var photoStyle = top.photoUrl ? "background-image:url('" + top.photoUrl + "')" : "";
  var initial = !top.photoUrl ? "<span>" + top.name.charAt(0) + "</span>" : "";
  var cat = top.category || 'Finalist';
  
  body.innerHTML = '<div class="spotlight-photo" style="' + photoStyle + '">' + initial + '</div>' +
    '<div class="spotlight-info">' +
      '<div class="spotlight-cat">' + cat + '</div>' +
      '<div class="spotlight-name">' + top.name + '</div>' +
      '<div class="spotlight-votes"><b>' + top.votes.toLocaleString() + '</b> votes · leading</div>' +
    '</div>' +
    '<button class="spotlight-cta" data-id="' + top.id + '">Vote for ' + top.name.split(" ")[0] + '</button>';
    
  body.querySelector(".spotlight-cta").onclick = function() { openVote(top.id); };
}

function renderGrid() {
  const ranked = contestants.slice().sort(function(a, b) { return b.votes - a.votes; });
  function rankOf(id) { return ranked.findIndex(function(c) { return c.id === id; }) + 1; }
  const shown = activeCat === "all" ? contestants : contestants.filter(function(c) { return c.category === activeCat; });

  grid.innerHTML = shown.map(function(c) {
    var hasName = c.name && c.name.trim();
    var hasPhoto = c.photoUrl && c.photoUrl.length;
    
    if (!hasName && !hasPhoto) {
      return '<div class="card empty"><div class="photo"><span class="slot-numeral">Nº ' + String(c.slot).padStart(2,'0') + '</span><span class="slot-hint">Awaiting Reveal</span></div></div>';
    }
    
    var r = rankOf(c.id);
    var rk = r <= 3 ? 'rank-' + r : '';
    var photoStyle = hasPhoto ? "background-image:url('" + c.photoUrl + "')" : "";
    var rankHtml = c.votes > 0 ? '<span class="rank ' + rk + '">' + (r === 1 ? '♛' : '#' + r) + '</span>' : '';
    var nameText = hasName ? c.name : 'To be announced';
    var catText = c.category || 'Finalist';
    var voteText = c.votes === 1 ? 'vote' : 'votes';
    var btnText = hasName ? 'Vote' : 'Coming Soon';
    var btnDisabled = hasName ? '' : 'disabled';
    
    return '<div class="card">' +
      '<div class="photo" style="' + photoStyle + '">' +
        '<span class="slot-label">Slot ' + String(c.slot).padStart(2,'0') + '</span>' +
        rankHtml +
      '</div>' +
      '<div class="info">' +
        '<h3>' + nameText + '</h3>' +
        '<div class="tag">' + catText + '</div>' +
        '<div class="votes"><b>' + c.votes.toLocaleString() + '</b><span>' + voteText + '</span></div>' +
        '<button class="vote-btn" data-id="' + c.id + '" ' + btnDisabled + '>' + btnText + '</button>' +
      '</div></div>';
  }).join("");

  document.getElementById("totalVotes").textContent = contestants.reduce(function(s, c) { return s + c.votes; }, 0).toLocaleString();
  document.getElementById("finalistCount").textContent = contestants.length;
}

function openVote(id) {
  activeId = Number(id); 
  const c = contestants.find(function(x) { return x.id === activeId; }); 
  if (!c) return;
  document.getElementById("modalName").textContent = c.name || "Vote";
  selectedTier = 0; 
  document.querySelectorAll(".tier").forEach(function(el, i) { el.classList.toggle("sel", i === 0); });
  document.getElementById("mpesaCode").value = ""; 
  updateSummary(); 
  overlay.classList.add("open");
}

grid.addEventListener("click", function(e) { 
  const btn = e.target.closest(".vote-btn"); 
  if (btn && !btn.disabled) openVote(btn.dataset.id); 
});

document.querySelectorAll(".tab").forEach(function(t) { 
  t.onclick = function() {
    activeCat = t.dataset.cat; 
    document.querySelectorAll(".tab").forEach(function(x) { x.classList.toggle("active", x === t); }); 
    renderGrid(); 
  };
});

document.getElementById("fabTop").onclick = function() {
    document.getElementById("spotlight").scrollIntoView({ behavior: "smooth" });
};

tiersEl.addEventListener("click", function(e) { 
  const btn = e.target.closest(".tier"); 
  if (!btn) return; 
  selectedTier = Number(btn.dataset.i); 
  document.querySelectorAll(".tier").forEach(function(el) { el.classList.remove("sel"); }); 
  btn.classList.add("sel"); 
  updateSummary(); 
});

function updateSummary() {
  const t = cfg.tiers[selectedTier]; 
  if (!t) return;
  var voteText = t.votes === 1 ? 'vote' : 'votes';
  document.getElementById("modalSub").textContent = t.votes + ' ' + voteText + ' selected';
  document.getElementById("sumAmount").textContent = 'KES ' + t.amount;
}

document.getElementById("closeBtn").onclick = function() { overlay.classList.remove("open"); };
overlay.addEventListener("click", function(e) { if (e.target === overlay) overlay.classList.remove("open"); });

document.getElementById("confirmBtn").onclick = async function() {
  const code = document.getElementById("mpesaCode").value.trim().toUpperCase();
  if (code.length < 8) return toast("Enter full code");
  
  const res = await fetch("/api/public/claim", { 
    method: "POST", 
    headers: { "Content-Type": "application/json" }, 
    body: JSON.stringify({ code: code, contestantId: activeId, tier: selectedTier }) 
  });
  
  const data = await res.json(); 
  toast(data.msg);
  if (data.ok) { 
    document.getElementById("mpesaCode").value = ""; 
    overlay.classList.remove("open"); 
  }
};

function toast(msg) { 
  toastEl.textContent = msg; 
  toastEl.classList.add("show"); 
  setTimeout(function() { toastEl.classList.remove("show"); }, 3400); 
}

boot(); 
setInterval(load, 20000);
