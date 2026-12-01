document.addEventListener('DOMContentLoaded', function () {

  // Barra: se vuelve blanca al hacer scroll
  var barra = document.getElementById('barra');
  function alHacerScroll() {
    if (barra) barra.classList.toggle('scrolled', window.scrollY > 40);
  }
  alHacerScroll();
  window.addEventListener('scroll', alHacerScroll, { passive: true });

  // Elementos que aparecen al llegar a ellos
  var elementos = document.querySelectorAll('.reveal');
  if ('IntersectionObserver' in window) {
    var observador = new IntersectionObserver(function (entradas) {
      entradas.forEach(function (e) {
        if (e.isIntersecting) {
          e.target.classList.add('visible');
          observador.unobserve(e.target);
        }
      });
    }, { threshold: 0.15 });
    elementos.forEach(function (el) { observador.observe(el); });
  } else {
    elementos.forEach(function (el) { el.classList.add('visible'); });
  }

  // Autoevaluación de síntomas (solo orientativa)
  var checks = document.querySelectorAll('#sintomas input');
  var barraNivel = document.getElementById('barra-nivel');
  var titulo = document.getElementById('res-titulo');
  var texto = document.getElementById('res-texto');

  function actualizar() {
    var n = 0;
    checks.forEach(function (c) { if (c.checked) n++; });
    barraNivel.style.width = (n / checks.length * 100) + '%';

    if (n === 0) {
      titulo.textContent = 'Selecciona tus síntomas';
      texto.textContent = 'Marca lo que sientes y aquí verás una orientación.';
    } else if (n <= 2) {
      titulo.textContent = 'Vale la pena una valoración';
      texto.textContent = 'Estos síntomas pueden tener varias causas. Un especialista puede revisarlos con un Eco-Doppler venoso.';
    } else {
      titulo.textContent = 'Te recomendamos agendar pronto';
      texto.textContent = 'Varios síntomas juntos merecen una valoración vascular. No esperes a que empeoren.';
    }
  }

  checks.forEach(function (c) { c.addEventListener('change', actualizar); });
});