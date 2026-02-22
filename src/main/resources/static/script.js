async function startGeometry() {

    const demo = document.getElementById("input1").value;
    const port = document.getElementById("select1").value;
    const output = document.getElementById("console1");

    output.innerHTML = "";
    console.log(demo);
    console.log(port);

    const response = await fetch(`/geometry?demo=${encodeURIComponent(demo)}&port=${port}`);

    const reader = response.body.getReader();
    const decoder = new TextDecoder();

    while (true) {
        const { value, done } = await reader.read();
        if (done) break;

        const text = decoder.decode(value);
        text.split("\n").forEach(line => {
            if (line.trim() !== "") {
                const div = document.createElement("div");
                div.textContent = line;
                output.appendChild(div);
                output.scrollTop = output.scrollHeight;
            }
        });
    }
}

async function startAFL() {

    const demo = document.getElementById("input2").value;
    const port = document.getElementById("select2").value;
    const output = document.getElementById("console2");

    output.innerHTML = "";

    const response = await fetch(`/afl?demo=${encodeURIComponent(demo)}&port=${port}`);

    const reader = response.body.getReader();
    const decoder = new TextDecoder();

    while (true) {
        const { value, done } = await reader.read();
        if (done) break;

        const text = decoder.decode(value);
        text.split("\n").forEach(line => {
            if (line.trim() !== "") {
                const div = document.createElement("div");
                div.textContent = line;
                output.appendChild(div);
                output.scrollTop = output.scrollHeight;
            }
        });
    }
}