// SPDX-License-Identifier: MIT
import { type Vsock, attachDomio } from "./linux-domio/domio.ts";

export function attach(vm: { vsock?: Vsock }, pane: { windows: HTMLElement }) {
	if (vm.vsock) attachDomio(vm.vsock, pane.windows);
}
