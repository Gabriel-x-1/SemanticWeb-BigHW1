(() => {
    const layer = document.getElementById('particle-layer');
    if (!layer) {
        return;
    }

    const maxPetals = 18;

    function spawnPetal() {
        const petal = document.createElement('span');
        petal.className = 'petal';

        const size = 6 + Math.random() * 10;
        const left = Math.random() * 100;
        const duration = 7 + Math.random() * 8;
        const delay = Math.random() * 4;

        petal.style.left = `${left}vw`;
        petal.style.width = `${size}px`;
        petal.style.height = `${size}px`;
        petal.style.animationDuration = `${duration}s`;
        petal.style.animationDelay = `${delay}s`;

        layer.appendChild(petal);

        setTimeout(() => {
            petal.remove();
        }, (duration + delay) * 1000);
    }

    for (let i = 0; i < maxPetals; i++) {
        spawnPetal();
    }

    setInterval(() => {
        if (layer.childElementCount < maxPetals) {
            spawnPetal();
        }
    }, 700);
})();
