// SPDX-License-Identifier: MIT
// Boots the kernel and the disk embedded in the page and connects the guest's
// console to a terminal.
import { createKernelOn } from "unkernel/core/create-kernel.ts";
import { checkSupport } from "unkernel/core/support.ts";
import { webPlatform } from "unkernel/web/platform.ts";
import { Terminal } from "xterm";
import { FitAddon } from "xterm-fit";

declare const GUEST_MEMORY_MIB: number;

const $ = (id: string) => document.getElementById(id)!;

const term = new Terminal({
	cursorBlink: true,
	fontFamily: '"JetBrains Mono", "Cascadia Mono", Menlo, Consolas, monospace',
	fontSize: innerWidth < 600 ? 12 : 15,
	scrollback: 5000,
	theme: { background: "#14110f", foreground: "#f3ece4", cursor: "#ff6a3d", selectionBackground: "#5a3a2c" },
});
const fit = new FitAddon();
term.loadAddon(fit);
term.open($("terminal"));
fit.fit();

function status(text: string, state: "busy" | "ready" | "off" | "error" = "busy") {
	$("status").textContent = text;
	document.body.dataset.state = state;
}

/** Decode and decompress the data of an inline element. */
async function embedded(id: string): Promise<Uint8Array> {
	const text = atob($(id).textContent!.trim());
	const packed = new Uint8Array(text.length);
	for (let i = 0; i < text.length; i++) packed[i] = text.charCodeAt(i);
	const stream = new Blob([packed]).stream().pipeThrough(new DecompressionStream("gzip"));
	return new Uint8Array(await new Response(stream).arrayBuffer());
}

/** A disk in memory: every boot starts from the embedded image. */
function memoryDisk(image: Uint8Array) {
	const data = image.slice();
	return {
		size: data.length,
		read(off: number, views: Uint8Array[]) {
			for (const v of views) {
				v.set(data.subarray(off, off + v.length));
				off += v.length;
			}
		},
		write(off: number, views: Uint8Array[]) {
			for (const v of views) {
				data.set(v, off);
				off += v.length;
			}
		},
	};
}

type Machine = Awaited<ReturnType<typeof createKernelOn>>;
let vm: Machine | undefined;
let loaded: Promise<[WebAssembly.Module, Uint8Array]> | undefined;

async function load(): Promise<[WebAssembly.Module, Uint8Array]> {
	const [kernel, disk] = await Promise.all([embedded("kernel"), embedded("disk")]);
	return [await WebAssembly.compile(kernel as BufferSource), disk];
}

async function boot() {
	$("restart").hidden = true;
	try {
		status("Unpacking");
		const support = await checkSupport();
		if (!support.ok) {
			throw new Error(`This browser cannot run the kernel: ${support.problems.join(", ")}. ` +
				"Use Chrome or Edge 137, Firefox 153, Safari 27, or newer.");
		}
		const [kernel, disk] = await (loaded ??= load());

		status("Booting");
		term.reset();
		const started = performance.now();
		let tail = "";
		const text = new TextDecoder();
		const machine = await createKernelOn(webPlatform(new URL("https://unkernel.invalid/")), {
			kernel,
			initrd: null,
			disks: [memoryDisk(disk)],
			cmdline: "console=hvc0 root=/dev/wda rw",
			memoryMiB: GUEST_MEMORY_MIB,
			consoleSize: { cols: term.cols, rows: term.rows },
			onOutput(bytes: Uint8Array) {
				term.write(bytes);
				if (document.body.dataset.state !== "busy") return;
				tail = (tail + text.decode(bytes, { stream: true })).slice(-200);
				if (/[#$] (\x1b\[[0-9;?]*[a-zA-Z])*$/.test(tail)) {
					status(`Running, booted in ${((performance.now() - started) / 1000).toFixed(1)} s`, "ready");
				}
			},
		});
		vm = machine;
		const end = await machine.exited;
		vm = undefined;
		status(end.code === 0 ? "Powered off" : `Stopped: ${end.reason}`, "off");
	} catch (e) {
		vm = undefined;
		const message = e instanceof Error ? e.message : String(e);
		status("Failed", "error");
		term.write(`\r\n${message}\r\n`);
	}
	$("restart").hidden = false;
}

term.onData((data) => vm?.write(data));
term.onResize(({ cols, rows }) => vm?.resize(cols, rows));
new ResizeObserver(() => fit.fit()).observe($("terminal"));

$("restart").addEventListener("click", () => void boot());
for (const button of document.querySelectorAll<HTMLButtonElement>("[data-run]")) {
	button.addEventListener("click", () => {
		vm?.write(`${button.dataset.run}\r`);
		term.focus();
	});
}
term.focus();
void boot();
