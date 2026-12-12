const canvas = document.getElementById("categoryChart");
if (canvas && Array.isArray(categoryLabels) && Array.isArray(categoryCounts)) {
    const ctx = canvas.getContext("2d");
    const maxVal = Math.max(...categoryCounts, 1);
    const barWidth = 60;
    const gap = 35;
    const baseY = 260;

    ctx.clearRect(0, 0, canvas.width, canvas.height);
    ctx.font = "13px Arial";

    categoryLabels.forEach((label, i) => {
        const count = categoryCounts[i] || 0;
        const barHeight = Math.round((count / maxVal) * 180);
        const x = 50 + i * (barWidth + gap);
        const y = baseY - barHeight;

        ctx.fillStyle = "orangered";
        ctx.fillRect(x, y, barWidth, barHeight);

        ctx.fillStyle = "black";
        ctx.fillText(String(count), x + 20, y - 8);
        ctx.fillText(label, x, baseY + 20);
    });
}