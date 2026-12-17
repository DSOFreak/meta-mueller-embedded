// SPDX-License-Identifier: MIT
import { type Vsock, attachSnowglobe } from "./dom-snowglobe/scene.ts";

export function attach(vm: { vsock?: Vsock }, pane: { background: HTMLElement }) {
	if (vm.vsock) attachSnowglobe(vm.vsock, pane.background);
}
