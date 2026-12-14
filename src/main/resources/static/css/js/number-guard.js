document.addEventListener('wheel', function (event) {
    var active = document.activeElement;
    if (active && active.tagName === 'INPUT' && active.type === 'number' && event.target === active) {
        event.preventDefault();
        active.blur();
    }
}, { passive: false, capture: true });