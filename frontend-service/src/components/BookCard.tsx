import Link from "next/link";
import { BookMarked } from "lucide-react";
import type { BookDto } from "@/types/api";
import { Badge } from "@/components/ui/badge";
import { formatCurrency } from "@/lib/utils";

const COVER_PALETTES = [
  "from-[#8c3d2b] to-[#5e271a]",
  "from-[#355342] to-[#21352a]",
  "from-[#3a4a63] to-[#232d3d]",
  "from-[#7c5c32] to-[#4f391d]",
  "from-[#5d3c58] to-[#392336]",
  "from-[#4c5b5c] to-[#2c3637]",
];

function paletteForId(id: number) {
  return COVER_PALETTES[Math.abs(id) % COVER_PALETTES.length];
}

export function BookCard({ book }: { book: BookDto }) {
  const inStock = (book.stockQuantity ?? 0) > 0;

  return (
    <Link
      href={`/books/${book.bookId}`}
      className="group flex flex-col overflow-hidden rounded-lg border border-border bg-card transition-all duration-200 hover:-translate-y-0.5 hover:border-primary/40 hover:shadow-[0_10px_28px_-14px_rgba(43,33,24,0.3)]"
    >
      {/* Tactile Cover / Cloth Spine */}
      <div className="relative aspect-[3/4] w-full overflow-hidden bg-secondary">
        {book.coverImageUrl ? (
          // eslint-disable-next-line @next/next/no-img-element
          <img
            src={book.coverImageUrl}
            alt={book.title}
            className="h-full w-full object-cover transition-transform duration-300 group-hover:scale-[1.03]"
          />
        ) : (
          <div
            className={`book-spine flex h-full w-full flex-col justify-between bg-gradient-to-br p-5 text-[#faf6ee] ${paletteForId(
              book.bookId
            )}`}
          >
            <div className="flex items-center justify-between text-[10px] uppercase tracking-[0.2em] text-[#faf6ee]/70">
              <span>{book.category || "Edition"}</span>
              <BookMarked className="h-3.5 w-3.5 opacity-80" />
            </div>
            <div>
              <h3 className="font-serif text-lg font-semibold leading-snug line-clamp-3">
                {book.title}
              </h3>
              <p className="mt-2 text-xs text-[#faf6ee]/80 line-clamp-1">
                {book.author}
              </p>
            </div>
            <div className="border-t border-[#faf6ee]/20 pt-2 font-mono text-[10px] text-[#faf6ee]/65">
              ISBN {book.isbn}
            </div>
          </div>
        )}
        <div className="absolute right-2.5 top-2.5">
          <Badge variant={inStock ? "sage" : "destructive"} className="bg-[#fffdf9]/95">
            {inStock ? `${book.stockQuantity} left` : "Out of stock"}
          </Badge>
        </div>
      </div>

      {/* Looseleaf Card Meta */}
      <div className="flex flex-1 flex-col justify-between p-4">
        <div>
          {book.category && (
            <p className="text-[11px] font-medium uppercase tracking-[0.12em] text-primary/85">
              {book.category}
            </p>
          )}
          <h3 className="mt-1 font-serif text-base font-semibold leading-snug text-foreground line-clamp-1 group-hover:text-primary transition-colors">
            {book.title}
          </h3>
          <p className="mt-0.5 text-sm text-muted-foreground line-clamp-1">
            by {book.author}
          </p>
        </div>

        <div className="mt-3 flex items-center justify-between border-t border-border/70 pt-3">
          <span className="font-serif text-base font-semibold text-foreground">
            {formatCurrency(book.price)}
          </span>
          <span className="text-xs font-medium text-primary group-hover:underline">
            View leaf →
          </span>
        </div>
      </div>
    </Link>
  );
}
