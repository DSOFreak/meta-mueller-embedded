// SPDX-License-Identifier: MIT
// Stands in for the page side of a driver that is not part of the build
// (IO_DOM and IO_DOM_SNOWGLOBE in recipes-dom/io-dom.inc).
type Attach = ((vsock: unknown, element: HTMLElement) => void) | undefined;

export const attachDomio: Attach = undefined;
export const attachSnowglobe: Attach = undefined;
