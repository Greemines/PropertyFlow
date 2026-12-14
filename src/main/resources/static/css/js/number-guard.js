document.addEventListener('wheel', function (event) {
    var active = document.activeElement;
    if (active && active.tagName === 'INPUT' && active.type === 'number' && active === event.target) {
        active.blur();
    }
}, { passive: true });